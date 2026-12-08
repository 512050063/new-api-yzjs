package com.newapi.yzjs.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.entity.PriceSource;
import com.newapi.yzjs.entity.PriceSyncTask;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.entity.dto.PriceSyncApplyDto;
import com.newapi.yzjs.entity.vo.PriceSyncPreviewVo;
import com.newapi.yzjs.mapper.PricingMapper;
import com.newapi.yzjs.mapper.PriceSyncTaskMapper;
import com.newapi.yzjs.service.IPriceSourceService;
import com.newapi.yzjs.service.IPriceSyncService;
import com.newapi.yzjs.util.SsrfGuard;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PriceSyncServiceImpl implements IPriceSyncService {

    private final IPriceSourceService priceSourceService;
    private final PricingMapper pricingMapper;
    private final PriceSyncTaskMapper taskMapper;
    private final SsrfGuard ssrfGuard;

    @Value("${price-source.timeout-seconds:10}")
    private int timeoutSeconds;

    public PriceSyncServiceImpl(IPriceSourceService priceSourceService, PricingMapper pricingMapper,
                                PriceSyncTaskMapper taskMapper, SsrfGuard ssrfGuard) {
        this.priceSourceService = priceSourceService;
        this.pricingMapper = pricingMapper;
        this.taskMapper = taskMapper;
        this.ssrfGuard = ssrfGuard;
    }

    @Override
    public PriceSyncPreviewVo preview(List<Long> sourceIds) {
        List<PriceSource> sources = priceSourceService.listEnabled().stream()
                .filter(s -> sourceIds == null || sourceIds.isEmpty() || sourceIds.contains(s.getId()))
                .toList();
        if (sources.isEmpty()) throw new BusinessException("没有可用的价格来源");

        // 本地价格基线
        Map<String, Map<String, Object>> localPrices = loadLocalPrices();

        // model -> list of (sourceName, price)
        Map<String, List<PriceSyncPreviewVo.PriceItem>> merged = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();
        int success = 0;

        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(timeoutSeconds)).build();
        for (PriceSource source : sources) {
            try {
                Map<String, Map<String, Object>> prices = fetchPrices(client, source);
                success++;
                for (Map.Entry<String, Map<String, Object>> e : prices.entrySet()) {
                    String model = e.getKey();
                    Map<String, Object> p = e.getValue();
                    Map<String, Object> lp = localPrices.get(model);
                    boolean same = lp != null && samePrice(lp, p);
                    PriceSyncPreviewVo.PriceItem item = PriceSyncPreviewVo.PriceItem.builder()
                            .sourceName(source.getName())
                            .modelRatio(num(p.get("modelRatio")))
                            .completionRatio(num(p.get("completionRatio")))
                            .cacheRatio(num(p.get("cacheRatio")))
                            .modelPrice(num(p.get("modelPrice")))
                            .sameAsLocal(same).build();
                    merged.computeIfAbsent(model, k -> new ArrayList<>()).add(item);
                }
            } catch (Exception ex) {
                log.warn("价格来源拉取失败: {} - {}", source.getName(), ex.getMessage());
                errors.add(source.getName() + ": " + ex.getMessage());
            }
        }

        if (success == 0) throw new BusinessException("所有价格来源拉取失败：" + String.join("; ", errors));

        // 保存预览任务
        PriceSyncTask task = new PriceSyncTask();
        task.setStatus("preview");
        task.setSourceCount(sources.size());
        task.setModelCount(merged.size());
        task.setDetailsJson(JSON.toJSONString(merged));
        task.setDeleted(0);
        task.setFinishedAt(System.currentTimeMillis() / 1000);
        taskMapper.insert(task);

        return PriceSyncPreviewVo.builder()
                .taskId(task.getId())
                .sourceCount(sources.size())
                .successCount(success)
                .modelCount(merged.size())
                .errors(errors)
                .models(merged).build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int apply(PriceSyncApplyDto dto) {
        if (dto.getTaskId() == null) throw new BusinessException("任务ID不能为空");
        PriceSyncTask task = taskMapper.selectById(dto.getTaskId());
        if (task == null || !"preview".equals(task.getStatus())) throw new BusinessException("任务不存在或已处理");
        if (dto.getSelections() == null || dto.getSelections().isEmpty()) throw new BusinessException("未选择要同步的价格");

        double rate = dto.getRate() == null || dto.getRate() <= 0 ? 1.0 : dto.getRate();
        int count = 0;
        for (Map.Entry<String, Map<String, Object>> e : dto.getSelections().entrySet()) {
            String model = e.getKey();
            if (dto.getModels() != null && !dto.getModels().isEmpty() && !dto.getModels().contains(model)) continue;
            Map<String, Object> p = e.getValue();

            LambdaQueryWrapper<Pricing> q = new LambdaQueryWrapper<Pricing>()
                    .eq(Pricing::getModelName, model).eq(Pricing::getDeleted, 0);
            Pricing pricing = pricingMapper.selectOne(q);
            boolean isNew = pricing == null;
            if (isNew) {
                pricing = new Pricing();
                pricing.setModelName(model);
                pricing.setDeleted(0);
            }
            if (p.containsKey("modelRatio")) pricing.setModelRatio(scale(num(p.get("modelRatio")), rate));
            if (p.containsKey("completionRatio")) pricing.setCompletionRatio(scale(num(p.get("completionRatio")), rate));
            if (p.containsKey("cacheRatio")) pricing.setCacheRatio(scale(num(p.get("cacheRatio")), rate));
            if (p.containsKey("modelPrice")) pricing.setModelPrice(scale(num(p.get("modelPrice")), rate));
            if (isNew) pricingMapper.insert(pricing); else pricingMapper.updateById(pricing);
            count++;
        }
        task.setStatus("applied");
        task.setFinishedAt(System.currentTimeMillis() / 1000);
        taskMapper.updateById(task);
        log.info("价格同步完成: taskId={}, models={}", task.getId(), count);
        return count;
    }

    @Override
    public void discard(Long taskId) {
        PriceSyncTask task = taskMapper.selectById(taskId);
        if (task == null) throw new BusinessException("任务不存在");
        task.setStatus("discarded");
        taskMapper.updateById(task);
    }

    private Map<String, Map<String, Object>> loadLocalPrices() {
        Map<String, Map<String, Object>> result = new HashMap<>();
        for (Pricing p : pricingMapper.selectList(new LambdaQueryWrapper<Pricing>().eq(Pricing::getDeleted, 0))) {
            Map<String, Object> m = new HashMap<>();
            m.put("modelRatio", p.getModelRatio());
            m.put("completionRatio", p.getCompletionRatio());
            m.put("cacheRatio", p.getCacheRatio());
            m.put("modelPrice", p.getModelPrice());
            result.put(p.getModelName(), m);
        }
        return result;
    }

    /** 从来源拉取价格，按 endpoint_type 解析成统一结构 */
    private Map<String, Map<String, Object>> fetchPrices(HttpClient client, PriceSource source) throws Exception {
        ssrfGuard.validate(source.getBaseUrl());
        String url = source.getBaseUrl();
        String type = source.getEndpointType();

        // 部分上游（如灵境）拉取账号价需要在请求头携带 API Key；密钥来自来源扩展配置，不写入日志。
        String apiKey = extractApiKey(source);
        String json = httpGet(client, url, apiKey);
        Map<String, Map<String, Object>> result = new LinkedHashMap<>();

        if ("openrouter".equals(type)) {
            JSONObject root = JSON.parseObject(json);
            JSONArray data = root.getJSONArray("data");
            if (data == null) return result;
            for (int i = 0; i < data.size(); i++) {
                JSONObject m = data.getJSONObject(i);
                String id = m.getString("id");
                if (!StringUtils.hasText(id)) continue;
                Map<String, Object> p = new HashMap<>();
                JSONObject pricing = m.getJSONObject("pricing");
                if (pricing != null) {
                    Double prompt = pricing.getDouble("prompt");
                    Double completion = pricing.getDouble("completion");
                    // OpenRouter 价格单位 USD/token，转换为 USD/1M token（平台倍率基准 2）
                    if (prompt != null) p.put("modelRatio", prompt * 1_000_000 / 2);
                    if (completion != null) p.put("completionRatio", completion * 1_000_000 / 2);
                }
                result.put(id, p);
            }
        } else if ("ratio_config".equals(type)) {
            JSONObject root = JSON.parseObject(json);
            // New API ratio_config: { "model_ratio": {...}, "completion_ratio": {...} }
            mergeRatioMap(result, root.getJSONObject("model_ratio"), "modelRatio");
            mergeRatioMap(result, root.getJSONObject("completion_ratio"), "completionRatio");
            if (result.isEmpty()) mergeRatioMap(result, root, "modelRatio");
        } else {
            // pricing 端点 / custom：兼容 {data:[{model_name, model_ratio,...}]} 与 {model: {...}} 两种结构
            JSONObject root = JSON.parseObject(json);
            JSONArray data = root.getJSONArray("data");
            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    JSONObject m = data.getJSONObject(i);
                    String model = firstText(m, "model_name", "model", "id");
                    if (model == null) continue;
                    result.put(model, extractPrice(m));
                }
            } else {
                for (String key : root.keySet()) {
                    Object v = root.get(key);
                    if (v instanceof JSONObject) result.put(key, extractPrice((JSONObject) v));
                }
            }
        }
        return result;
    }

    private void mergeRatioMap(Map<String, Map<String, Object>> result, JSONObject map, String key) {
        if (map == null) return;
        for (String model : map.keySet()) {
            result.computeIfAbsent(model, k -> new HashMap<>()).put(key, map.getDouble(model));
        }
    }

    private Map<String, Object> extractPrice(JSONObject m) {
        Map<String, Object> p = new HashMap<>();
        putIfPresent(p, m, "modelRatio", "model_ratio", "modelRatio", "input", "prompt");
        putIfPresent(p, m, "completionRatio", "completion_ratio", "completionRatio", "output", "completion");
        putIfPresent(p, m, "cacheRatio", "cache_ratio", "cacheRatio");
        putIfPresent(p, m, "modelPrice", "model_price", "modelPrice");
        return p;
    }

    private void putIfPresent(Map<String, Object> p, JSONObject m, String target, String... keys) {
        for (String k : keys) { if (m.containsKey(k)) { p.put(target, m.getDouble(k)); return; } }
    }

    private String firstText(JSONObject m, String... keys) {
        for (String k : keys) { String v = m.getString(k); if (StringUtils.hasText(v)) return v; }
        return null;
    }

    private String httpGet(HttpClient client, String url) throws Exception {
        return httpGet(client, url, null);
    }

    private String httpGet(HttpClient client, String url, String apiKey) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(timeoutSeconds));
        if (StringUtils.hasText(apiKey)) {
            builder.header("Authorization", "Bearer " + apiKey);
        }
        HttpResponse<String> resp = client.send(builder.GET().build(), HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300)
            throw new BusinessException("HTTP " + resp.statusCode());
        return resp.body();
    }

    /** 从价格来源的扩展配置 JSON 中读取 apiKey（仅用于服务端请求上游，不输出日志） */
    private String extractApiKey(PriceSource source) {
        if (!StringUtils.hasText(source.getExtraConfig())) return null;
        try {
            JSONObject extra = JSON.parseObject(source.getExtraConfig());
            return extra.getString("apiKey");
        } catch (Exception e) {
            log.warn("价格来源[{}]扩展配置解析失败，忽略 apiKey", source.getName());
            return null;
        }
    }

    private Double num(Object v) { return v == null ? null : ((Number) v).doubleValue(); }
    private Double scale(Double v, double rate) { return v == null ? null : v * rate; }
    private boolean samePrice(Map<String, Object> a, Map<String, Object> b) {
        return Objects.equals(num(a.get("modelRatio")), num(b.get("modelRatio")))
                && Objects.equals(num(a.get("completionRatio")), num(b.get("completionRatio")));
    }
}

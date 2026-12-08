# AI Creation Tool Model Tag Routing Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the AI creation tool read `pricing.tag_name` directly and route priced, enabled, token-allowed models into the image, video, and reverse-prompt workbenches without model-name or provider-domain classification.

**Architecture:** The backend remains the source of truth for the enabled-channel plus pricing intersection and adds the original `tagName` to `GET /api/user/creation-models`. The frontend normalizes that finite tag set and filters each workbench by tag; endpoint metadata remains separate and is used only by request adapters. No schema migration or automatic capability probing is introduced.

**Tech Stack:** Java 17, Spring Boot 3.4, MyBatis-Plus, JUnit 5, Mockito, AssertJ, Vue 3 shell, React 19 embedded workbench, TypeScript 5.9, Vitest, Vite.

---

## Repositories and File Responsibilities

Backend worktree:

```text
C:\Users\10430\.codex\worktrees\new-api-yzjs\ai-creation-tool-integration
```

- `src/main/java/com/newapi/yzjs/controller/UserController.java`: intersects enabled channel models with pricing records, preserves model tags, and keeps endpoint routing metadata separate.
- `src/main/java/com/newapi/yzjs/entity/vo/CreationModelVo.java`: response contract for the creation-tool model list.
- `src/test/java/com/newapi/yzjs/controller/CreationModelControllerTest.java`: source-of-truth, filtering, deduplication, and endpoint-boundary tests.

Frontend worktree:

```text
C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration
```

- `src/features/creation-tool/bridge/creation-tool-api.ts`: API normalization, finite model-tag type, token allowlist, and tag filtering.
- `src/features/creation-tool/bridge/creation-models.test.ts`: tag-routing and token-filtering tests.
- `src/features/creation-tool/bridge/creation-tool-api.test.ts`: account-session contract test.
- `src/features/creation-tool/bridge/creation-tool-config.test.ts`: fixtures for persisted preference validation.
- `src/features/creation-tool/bridge/relay-client.test.ts`: endpoint metadata remains independent of model tags.
- `src/features/creation-tool/react/CreationToolWorkbench.tsx`: selects models by tag and blocks unsupported video requests.
- `src/features/creation-tool/react/CreationToolWorkbench.test.tsx`: workbench-level routing and disabled-state tests.
- `src/features/creation-tool/react/components/CurrentStationConfigPanel.tsx`: displays the administrator-confirmed model tag rather than inferred capabilities.

No SQL file, entity table, pricing write API, channel write API, or remote database row is modified by this plan.

### Task 1: Lock the Backend Contract with Failing Tests

**Files:**
- Modify: `C:\Users\10430\.codex\worktrees\new-api-yzjs\ai-creation-tool-integration\src\test\java\com\newapi\yzjs\controller\CreationModelControllerTest.java`

- [ ] **Step 1: Replace capability-inference assertions with tag-source assertions**

Add a controller factory inside the test class so each test only supplies channel and pricing mocks:

```java
private static UserController controller(
        IChannelService channelService,
        IPricingService pricingService) {
    return new UserController(
            mock(IUserService.class),
            mock(ILogService.class),
            mock(IOptionService.class),
            channelService,
            mock(CaptchaService.class),
            mock(EmailVerificationService.class),
            mock(EmailService.class),
            pricingService
    );
}
```

Replace the old model-capability tests with tests equivalent to the following:

```java
@Test
void returnsPricingTagsWithoutInferringCategoryFromModelNames() {
    IChannelService channels = mock(IChannelService.class);
    IPricingService pricing = mock(IPricingService.class);
    Channel channel = new Channel();
    channel.setBaseUrl("https://www.muxtech.cc");
    channel.setModels("video-looking-image,opaque-video,opaque-multimodal,plain-text,voice-model");
    when(channels.getEnabledChannels()).thenReturn(List.of(channel));
    when(pricing.getPricingByModelName("video-looking-image"))
            .thenReturn(new PricingVo().setTagName("图片"));
    when(pricing.getPricingByModelName("opaque-video"))
            .thenReturn(new PricingVo().setTagName("视频"));
    when(pricing.getPricingByModelName("opaque-multimodal"))
            .thenReturn(new PricingVo().setTagName("多模态模型"));
    when(pricing.getPricingByModelName("plain-text"))
            .thenReturn(new PricingVo().setTagName("文本"));
    when(pricing.getPricingByModelName("voice-model"))
            .thenReturn(new PricingVo().setTagName("语音"));

    List<CreationModelVo> result = controller(channels, pricing).getCreationModels().getData();

    assertThat(result).extracting(CreationModelVo::getTagName)
            .containsExactly("图片", "视频", "多模态模型", "文本", "语音");
    assertThat(result.get(0).getSupportedEndpointTypes()).containsExactly("images/generations");
    assertThat(result.get(1).getSupportedEndpointTypes()).containsExactly("contents/generations/tasks");
    assertThat(result.get(2).getSupportedEndpointTypes()).containsExactly("chat/completions");
}

@Test
void skipsUnpricedBlankTagAndUnknownTagModels() {
    IChannelService channels = mock(IChannelService.class);
    IPricingService pricing = mock(IPricingService.class);
    Channel channel = new Channel();
    channel.setModels("unpriced,blank,unknown,priced-image");
    when(channels.getEnabledChannels()).thenReturn(List.of(channel));
    when(pricing.getPricingByModelName("unpriced")).thenReturn(null);
    when(pricing.getPricingByModelName("blank")).thenReturn(new PricingVo().setTagName(" "));
    when(pricing.getPricingByModelName("unknown")).thenReturn(new PricingVo().setTagName("嵌入"));
    when(pricing.getPricingByModelName("priced-image"))
            .thenReturn(new PricingVo().setTagName("图片"));

    assertThat(controller(channels, pricing).getCreationModels().getData())
            .extracting(CreationModelVo::getModel)
            .containsExactly("priced-image");
}

@Test
void deduplicatesModelsAndDoesNotUseMuxHostAsTheCategory() {
    IChannelService channels = mock(IChannelService.class);
    IPricingService pricing = mock(IPricingService.class);
    Channel mux = new Channel();
    mux.setBaseUrl("https://www.muxtech.cc");
    mux.setModels("same-model");
    Channel duplicate = new Channel();
    duplicate.setBaseUrl("https://provider.example");
    duplicate.setModels("same-model");
    when(channels.getEnabledChannels()).thenReturn(List.of(mux, duplicate));
    when(pricing.getPricingByModelName("same-model"))
            .thenReturn(new PricingVo().setTagName("文本"));

    List<CreationModelVo> result = controller(channels, pricing).getCreationModels().getData();

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getTagName()).isEqualTo("文本");
    assertThat(result.get(0).getSupportedEndpointTypes()).containsExactly("chat/completions");
}

@Test
void skipsOneAmbiguousPricingLookupWithoutFailingTheWholeResponse() {
    IChannelService channels = mock(IChannelService.class);
    IPricingService pricing = mock(IPricingService.class);
    Channel channel = new Channel();
    channel.setModels("ambiguous,good-image");
    when(channels.getEnabledChannels()).thenReturn(List.of(channel));
    when(pricing.getPricingByModelName("ambiguous"))
            .thenThrow(new IllegalStateException("duplicate active pricing rows"));
    when(pricing.getPricingByModelName("good-image"))
            .thenReturn(new PricingVo().setTagName("图片"));

    assertThat(controller(channels, pricing).getCreationModels().getData())
            .extracting(CreationModelVo::getModel)
            .containsExactly("good-image");
}
```

- [ ] **Step 2: Run the focused backend test and confirm red state**

Run from the backend worktree:

```powershell
mvn.cmd -Dtest=CreationModelControllerTest test
```

Expected: `FAIL` during compilation or assertions because `CreationModelVo.getTagName()` does not exist and unpriced or unknown-tag models are still returned.

- [ ] **Step 3: Commit the backend contract tests**

```powershell
git add src/test/java/com/newapi/yzjs/controller/CreationModelControllerTest.java
git commit -m "test: define creation model tag contract"
```

Expected: the commit contains only the controller test change. If the file already contains uncommitted integration work, inspect `git diff --cached` before committing and keep all staged content limited to this feature.

### Task 2: Implement the Backend Tag Contract

**Files:**
- Modify: `C:\Users\10430\.codex\worktrees\new-api-yzjs\ai-creation-tool-integration\src\main\java\com\newapi\yzjs\entity\vo\CreationModelVo.java`
- Modify: `C:\Users\10430\.codex\worktrees\new-api-yzjs\ai-creation-tool-integration\src\main\java\com\newapi\yzjs\controller\UserController.java`
- Test: `C:\Users\10430\.codex\worktrees\new-api-yzjs\ai-creation-tool-integration\src\test\java\com\newapi\yzjs\controller\CreationModelControllerTest.java`

- [ ] **Step 1: Replace inferred capabilities with the original pricing tag in the response VO**

Make `CreationModelVo` expose only fields the new client uses:

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(name = "CreationModelVo", description = "AI 创作工具模型标签")
public class CreationModelVo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模型名称")
    private String model;

    @Schema(description = "模型定价中配置的原始标签")
    private String tagName;

    @Schema(description = "是否存在真实定价记录")
    private boolean hasPricing;

    @Schema(description = "请求适配器可使用的中转端点")
    private List<String> supportedEndpointTypes;
}
```

Do not add a new database field and do not retain a response field that describes inferred fine-grained capabilities.

- [ ] **Step 2: Build candidates from enabled channels and exact pricing tags**

Add constants and a helper in `UserController`:

```java
private static final Set<String> CREATION_MODEL_TAGS = Set.of(
        "文本", "语音", "图片", "视频", "多模态模型");

static List<String> creationEndpointsForTag(String tagName, boolean muxVideoChannel) {
    return switch (tagName) {
        case "图片" -> List.of("images/generations");
        case "视频" -> muxVideoChannel
                ? List.of("contents/generations/tasks")
                : List.of();
        case "文本", "多模态模型" -> List.of("chat/completions");
        case "语音" -> List.of();
        default -> List.of();
    };
}
```

Replace `getCreationModels()` with logic equivalent to:

```java
@GetMapping("/creation-models")
public Result<List<CreationModelVo>> getCreationModels() {
    Map<String, Boolean> muxVideoByModel = new LinkedHashMap<>();

    for (Channel channel : channelService.getEnabledChannels()) {
        if (!StringUtils.hasText(channel.getModels())) continue;
        boolean muxVideoChannel = isMuxVideoChannel(channel);
        for (String rawModel : channel.getModels().split(",")) {
            String model = rawModel.trim();
            if (!StringUtils.hasText(model)) continue;
            muxVideoByModel.merge(model, muxVideoChannel, Boolean::logicalOr);
        }
    }

    List<CreationModelVo> result = new ArrayList<>();
    for (Map.Entry<String, Boolean> entry : muxVideoByModel.entrySet()) {
        String model = entry.getKey();
        try {
            PricingVo pricing = pricingService.getPricingByModelName(model);
            if (pricing == null || !StringUtils.hasText(pricing.getTagName())) {
                log.debug("Creation model skipped: missing pricing or tag, model={}", model);
                continue;
            }
            String tagName = pricing.getTagName().trim();
            if (!CREATION_MODEL_TAGS.contains(tagName)) {
                log.warn("Creation model skipped: unsupported pricing tag, model={}, tag={}", model, tagName);
                continue;
            }
            result.add(CreationModelVo.builder()
                    .model(model)
                    .tagName(tagName)
                    .hasPricing(true)
                    .supportedEndpointTypes(creationEndpointsForTag(tagName, entry.getValue()))
                    .build());
        } catch (RuntimeException exception) {
            log.warn("Creation model skipped because pricing lookup is ambiguous or invalid, model={}", model, exception);
        }
    }
    return Result.ok(result);
}
```

Delete `hasImagePricingCategory()` and all `capabilitiesByModel` handling. Keep `isMuxVideoChannel()` only for choosing the already-supported MUX video request endpoint; it must not decide `tagName` or workbench membership.

- [ ] **Step 3: Run the backend tests and confirm green state**

```powershell
mvn.cmd -Dtest=CreationModelControllerTest test
```

Expected: `BUILD SUCCESS`, with all `CreationModelControllerTest` methods passing.

- [ ] **Step 4: Run backend compilation to catch response-contract consumers**

```powershell
mvn.cmd -DskipTests compile
```

Expected: `BUILD SUCCESS`; no Java code references removed `CreationModelVo.capabilities` accessors.

- [ ] **Step 5: Commit the backend implementation**

```powershell
git add src/main/java/com/newapi/yzjs/controller/UserController.java src/main/java/com/newapi/yzjs/entity/vo/CreationModelVo.java
git commit -m "feat: route creation models by pricing tag"
```

### Task 3: Make the Frontend API Adapter Fail Closed on Model Tags

**Files:**
- Modify: `C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration\src\features\creation-tool\bridge\creation-models.test.ts`
- Modify: `C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration\src\features\creation-tool\bridge\creation-tool-api.test.ts`
- Modify: `C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration\src\features\creation-tool\bridge\creation-tool-api.ts`

- [ ] **Step 1: Write failing tag-normalization and routing tests**

Change `creation-models.test.ts` to use source tags and assert no name inference:

```ts
import {
  filterUsableCreationModelsByTag,
  loadCreationSession,
  tokenAllowsCreationModel,
  type CreationToolHttpClient,
} from './creation-tool-api'

it('routes only priced models by the original pricing tag', async () => {
  const get = vi.fn(async (url: string) => {
    if (url === '/api/user/current') {
      return { code: 200, data: { id: 7, username: 'alice', quota: 100, usedQuota: 0 } }
    }
    if (url === '/api/user/creation-models') {
      return {
        code: 200,
        data: [
          { model: 'video-looking-image', tagName: '图片', hasPricing: true, supportedEndpointTypes: ['images/generations'] },
          { model: 'opaque-video', tagName: '视频', hasPricing: true, supportedEndpointTypes: ['contents/generations/tasks'] },
          { model: 'opaque-multimodal', tagName: '多模态模型', hasPricing: true, supportedEndpointTypes: ['chat/completions'] },
          { model: 'unpriced-image', tagName: '图片', hasPricing: false, supportedEndpointTypes: ['images/generations'] },
          { model: 'unknown', tagName: '嵌入', hasPricing: true, supportedEndpointTypes: [] },
        ],
      }
    }
    throw new Error(`unexpected GET ${url}`)
  })
  const client = {
    get,
    post: vi.fn(async () => ({ code: 200, data: { records: [] } })),
  } as CreationToolHttpClient

  const session = await loadCreationSession(client)

  expect(session.models.map((model) => model.model)).toEqual([
    'video-looking-image', 'opaque-video', 'opaque-multimodal',
  ])
  expect(filterUsableCreationModelsByTag(session.models, '图片').map((model) => model.model))
    .toEqual(['video-looking-image'])
  expect(filterUsableCreationModelsByTag(session.models, '视频').map((model) => model.model))
    .toEqual(['opaque-video'])
  expect(filterUsableCreationModelsByTag(session.models, '多模态模型').map((model) => model.model))
    .toEqual(['opaque-multimodal'])
})
```

Replace the allowlist assertion with the exact tag-aware form:

```ts
it('applies the selected token model allowlist after tag routing', () => {
  const token = {
    id: 9,
    userId: 7,
    name: 'limited',
    status: 1,
    expiredTime: 0,
    remainQuota: 100,
    modelLimitsEnabled: true,
    modelLimits: 'image-model',
  }
  const models = [
    { model: 'image-model', tagName: '图片' as const, hasPricing: true as const, supportedEndpointTypes: ['images/generations'] },
    { model: 'video-model', tagName: '视频' as const, hasPricing: true as const, supportedEndpointTypes: ['contents/generations/tasks'] },
  ]

  expect(tokenAllowsCreationModel(token, 'image-model')).toBe(true)
  expect(tokenAllowsCreationModel(token, 'video-model')).toBe(false)
  expect(filterUsableCreationModelsByTag(models, '图片', token).map((model) => model.model))
    .toEqual(['image-model'])
  expect(filterUsableCreationModelsByTag(models, '视频', token)).toEqual([])
})
```

In `creation-tool-api.test.ts`, make the backend fixture and normalized expectation identical:

```ts
{
  model: 'deepseek-chat',
  tagName: '文本',
  hasPricing: true,
  supportedEndpointTypes: ['chat/completions'],
}
```

- [ ] **Step 2: Run the focused frontend tests and confirm red state**

Run from the frontend worktree:

```powershell
npm.cmd exec vitest -- run src/features/creation-tool/bridge/creation-models.test.ts src/features/creation-tool/bridge/creation-tool-api.test.ts --environment jsdom
```

Expected: `FAIL` because `filterUsableCreationModelsByTag` and `CreationModel.tagName` do not exist and the adapter still accepts inferred capabilities.

- [ ] **Step 3: Implement the finite tag contract and defensive filtering**

Replace `CreationCapability` with:

```ts
export const creationModelTags = ['文本', '语音', '图片', '视频', '多模态模型'] as const
export type CreationModelTag = typeof creationModelTags[number]

const supportedModelTags = new Set<string>(creationModelTags)

export interface CreationModel {
  model: string
  tagName: CreationModelTag
  hasPricing: true
  supportedEndpointTypes: string[]
}
```

In `normalizeModels`, validate the backend response before returning a model:

```ts
const rawTagName = typeof item.tagName === 'string' ? item.tagName.trim() : ''
if (!model || seen.has(model) || item.hasPricing !== true || !supportedModelTags.has(rawTagName)) {
  return []
}
seen.add(model)
const tagName = rawTagName as CreationModelTag
return [{ model, tagName, hasPricing: true, supportedEndpointTypes }]
```

Replace capability filtering with direct tag filtering:

```ts
export function filterUsableCreationModelsByTag(
  models: CreationModel[],
  tagName: CreationModelTag,
  token?: CreationToken,
): CreationModel[] {
  return models.filter((model) => (
    model.tagName === tagName
    && (!token || tokenAllowsCreationModel(token, model.model))
  ))
}
```

Do not inspect `model` strings or model descriptions while normalizing.

- [ ] **Step 4: Run the focused adapter tests and confirm green state**

```powershell
npm.cmd exec vitest -- run src/features/creation-tool/bridge/creation-models.test.ts src/features/creation-tool/bridge/creation-tool-api.test.ts --environment jsdom
```

Expected: both test files pass.

- [ ] **Step 5: Commit the frontend adapter contract**

```powershell
git add src/features/creation-tool/bridge/creation-tool-api.ts src/features/creation-tool/bridge/creation-models.test.ts src/features/creation-tool/bridge/creation-tool-api.test.ts
git commit -m "feat: filter creation models by pricing tag"
```

### Task 4: Route the Three Workbenches by Tag

**Files:**
- Modify: `C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration\src\features\creation-tool\react\CreationToolWorkbench.tsx`
- Modify: `C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration\src\features\creation-tool\react\CreationToolWorkbench.test.tsx`
- Modify: `C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration\src\features\creation-tool\react\components\CurrentStationConfigPanel.tsx`

- [ ] **Step 1: Add a failing workbench rendering test with opaque model names**

Use a session containing one model per current workbench:

```ts
models: [
  { model: 'opaque-a', tagName: '图片', hasPricing: true, supportedEndpointTypes: ['images/generations'] },
  { model: 'opaque-b', tagName: '视频', hasPricing: true, supportedEndpointTypes: ['contents/generations/tasks'] },
  { model: 'opaque-c', tagName: '多模态模型', hasPricing: true, supportedEndpointTypes: ['chat/completions'] },
]
```

Add these helpers after the existing `afterEach` block:

```tsx
function modelSelect(labelText: string): HTMLSelectElement {
  const label = Array.from(container?.querySelectorAll('label') ?? [])
    .find((item) => item.querySelector('span')?.textContent === labelText)
  const select = label?.querySelector('select')
  if (!(select instanceof HTMLSelectElement)) throw new Error(`missing select: ${labelText}`)
  return select
}

async function clickTab(label: string): Promise<void> {
  const button = Array.from(container?.querySelectorAll('button') ?? [])
    .find((item) => item.textContent?.includes(label))
  if (!(button instanceof HTMLButtonElement)) throw new Error(`missing tab: ${label}`)
  await act(async () => button.dispatchEvent(new MouseEvent('click', { bubbles: true })))
}
```

Use this exact tag-routing test:

```tsx
it('routes opaque model names by pricing tag', async () => {
  const taggedSession: CreationSession = {
    ...session,
    models: [
      { model: 'opaque-a', tagName: '图片', hasPricing: true, supportedEndpointTypes: ['images/generations'] },
      { model: 'opaque-b', tagName: '视频', hasPricing: true, supportedEndpointTypes: ['contents/generations/tasks'] },
      { model: 'opaque-c', tagName: '多模态模型', hasPricing: true, supportedEndpointTypes: ['chat/completions'] },
    ],
  }
  container = document.createElement('div')
  document.body.appendChild(container)
  const root = createRoot(container)
  await act(async () => root.render(
    <CreationToolWorkbench
      session={taggedSession}
      preferences={preferences}
      runtimeTokenKeyLoaded
      imageHistory={[]}
      videoHistory={[]}
      onPreferencesChange={() => undefined}
      onTokenChange={async () => undefined}
      onLoadTokenKey={async () => undefined}
      onGenerateImages={async () => []}
      onReverseImage={async () => ''}
      onGenerateVideo={async () => ''}
      onDeleteHistory={async () => undefined}
    />,
  ))

  expect(Array.from(modelSelect('图片模型').options).map((option) => option.value)).toEqual(['opaque-a'])
  await clickTab('视频工作台')
  expect(Array.from(modelSelect('视频模型').options).map((option) => option.value)).toEqual(['opaque-b'])
  await clickTab('图片反推提示词')
  expect(Array.from(modelSelect('图片理解模型').options).map((option) => option.value)).toEqual(['opaque-c'])
  expect(container.textContent).toContain('图片')
  expect(container.textContent).toContain('视频')
  expect(container.textContent).toContain('多模态模型')

  await act(async () => root.unmount())
})
```

Use this exact unsupported-video test:

```tsx
it('shows but disables a video model with no registered endpoint', async () => {
  const unsupportedSession: CreationSession = {
    ...session,
    models: [{ model: 'opaque-video', tagName: '视频', hasPricing: true, supportedEndpointTypes: [] }],
  }
  container = document.createElement('div')
  document.body.appendChild(container)
  const root = createRoot(container)
  await act(async () => root.render(
    <CreationToolWorkbench
      session={unsupportedSession}
      preferences={preferences}
      runtimeTokenKeyLoaded
      imageHistory={[]}
      videoHistory={[]}
      onPreferencesChange={() => undefined}
      onTokenChange={async () => undefined}
      onLoadTokenKey={async () => undefined}
      onGenerateImages={async () => []}
      onReverseImage={async () => ''}
      onGenerateVideo={async () => ''}
      onDeleteHistory={async () => undefined}
    />,
  ))

  await clickTab('视频工作台')
  expect(Array.from(modelSelect('视频模型').options).map((option) => option.value)).toEqual(['opaque-video'])
  expect(container.textContent).toContain('当前渠道未登记可用的视频接口')
  expect(container.querySelector<HTMLButtonElement>('[data-action="generate-video"]')?.disabled).toBe(true)

  await act(async () => root.unmount())
})
```

- [ ] **Step 2: Run the workbench test and confirm red state**

```powershell
npm.cmd exec vitest -- run src/features/creation-tool/react/CreationToolWorkbench.test.tsx --environment jsdom
```

Expected: `FAIL` because the component still filters on `capabilities` and does not expose the unsupported-video state.

- [ ] **Step 3: Replace capability filters with tag filters**

Update imports and model selection:

```ts
import {
  filterUsableCreationModelsByTag,
  findCreationToken,
  isActiveCreationToken,
  type CreationModel,
  type CreationSession,
} from '../bridge/creation-tool-api'
import { resolveVideoEndpoint } from '../bridge/relay-client'

const imageModels = useMemo(
  () => filterUsableCreationModelsByTag(session.models, '图片', selectedToken),
  [session.models, selectedToken],
)
const videoModels = useMemo(
  () => filterUsableCreationModelsByTag(session.models, '视频', selectedToken),
  [session.models, selectedToken],
)
const reverseModels = useMemo(
  () => filterUsableCreationModelsByTag(session.models, '多模态模型', selectedToken),
  [session.models, selectedToken],
)
const videoEndpointAvailable = videoModel ? resolveVideoEndpoint(videoModel) !== null : false
```

Change the video button and add an explicit info notice:

```tsx
{videoModel && !videoEndpointAvailable ? (
  <InlineNotice type="info">当前渠道未登记可用的视频接口</InlineNotice>
) : null}
<button
  data-action="generate-video"
  type="button"
  className="creation-primary-button"
  disabled={videoBusy || !runtimeTokenKeyLoaded || !videoModel || !videoEndpointAvailable || !videoPrompt.trim()}
  onClick={() => void runVideo()}
>
  {videoBusy ? <LoaderCircle className="creation-spin" size={17} /> : <Sparkles size={17} />}
  {videoBusy ? '任务处理中' : '开始生成'}
</button>
```

In `CurrentStationConfigPanel.tsx`, remove `capabilityLabel()` and display the source tag:

```tsx
<span>{model.tagName}</span>
```

- [ ] **Step 4: Run the workbench test and confirm green state**

```powershell
npm.cmd exec vitest -- run src/features/creation-tool/react/CreationToolWorkbench.test.tsx --environment jsdom
```

Expected: all workbench tests pass; no model-name inference is needed.

- [ ] **Step 5: Commit the workbench routing change**

```powershell
git add src/features/creation-tool/react/CreationToolWorkbench.tsx src/features/creation-tool/react/CreationToolWorkbench.test.tsx src/features/creation-tool/react/components/CurrentStationConfigPanel.tsx
git commit -m "feat: route creation workbenches by model tag"
```

### Task 5: Update Remaining Typed Fixtures and Preserve Endpoint Separation

**Files:**
- Modify: `C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration\src\features\creation-tool\bridge\creation-tool-config.test.ts`
- Modify: `C:\Users\10430\.codex\worktrees\web-vue\ai-creation-tool-integration\src\features\creation-tool\bridge\relay-client.test.ts`

- [ ] **Step 1: Update every typed `CreationModel` fixture**

Update every remaining fixture in the two listed files and remove `capabilities`. Use these exact mappings:

```ts
{ model: 'deepseek-chat', tagName: '文本', hasPricing: true, supportedEndpointTypes: ['chat/completions'] }
{ model: 'other-model', tagName: '文本', hasPricing: true, supportedEndpointTypes: ['chat/completions'] }
{ model: 'image-model', tagName: '图片', hasPricing: true, supportedEndpointTypes: ['images/generations'] }
{ model: 'video-model', tagName: '视频', hasPricing: true, supportedEndpointTypes: ['contents/generations/tasks'] }
{ model: 'opaque-model-name', tagName: '视频', hasPricing: true, supportedEndpointTypes: ['contents/generations/tasks'] }
{ model: 'video-looking-name', tagName: '视频', hasPricing: true, supportedEndpointTypes: [] }
```

In `relay-client.test.ts`, preserve the assertion that endpoint selection uses only `supportedEndpointTypes`:

```ts
expect(resolveVideoEndpoint({
  model: 'video-looking-name',
  tagName: '视频',
  hasPricing: true,
  supportedEndpointTypes: [],
})).toBeNull()
```

This proves that a `视频` tag does not invent a request path.

- [ ] **Step 2: Run the complete creation-tool test set**

```powershell
npm.cmd exec vitest -- run src/features/creation-tool --environment jsdom
```

Expected: all creation-tool tests pass. Any failure caused by a missing `tagName` must be fixed by adding the correct explicit fixture tag, not by making the field optional.

- [ ] **Step 3: Run creation-tool type checking**

```powershell
npm.cmd run typecheck:creation-tool
```

Expected: exit code `0`; no references to `CreationCapability`, `capabilities`, or `filterUsableCreationModels` remain under `src/features/creation-tool`.

- [ ] **Step 4: Verify removed inference symbols are absent**

```powershell
rg -n "CreationCapability|capabilities|filterUsableCreationModels\(" src/features/creation-tool
```

Expected: no matches. Matches in the historical design document do not count because this command is limited to source files.

- [ ] **Step 5: Commit fixture and endpoint-boundary updates**

```powershell
git add src/features/creation-tool/bridge/creation-tool-config.test.ts src/features/creation-tool/bridge/relay-client.test.ts
git commit -m "test: preserve creation endpoint boundaries"
```

### Task 6: Full Static Verification

**Files:**
- No source changes expected.

- [ ] **Step 1: Run the complete focused backend test suite**

```powershell
mvn.cmd -Dtest=CreationModelControllerTest,RelayAccessControlTest test
```

Expected: `BUILD SUCCESS` and all selected tests pass.

- [ ] **Step 2: Build the backend artifact**

```powershell
mvn.cmd -DskipTests package
```

Expected: `BUILD SUCCESS` and an updated JAR under `target/`.

- [ ] **Step 3: Run all creation-tool frontend tests**

```powershell
npm.cmd exec vitest -- run src/features/creation-tool --environment jsdom
```

Expected: all test files pass with zero failed tests.

- [ ] **Step 4: Run frontend type checking and production build**

```powershell
npm.cmd run typecheck:creation-tool
npm.cmd run build
```

Expected: both commands exit `0`; Vite produces `dist/` without TypeScript or bundling errors.

- [ ] **Step 5: Review the final source diff**

Run in each worktree:

```powershell
git diff --check
git status --short
```

Expected: no whitespace errors, no SQL changes, no secret files, and no unrelated files staged by this implementation.

### Task 7: Runtime, API, and Browser Verification

**Files:**
- No source changes expected unless verification exposes a defect; any defect requires a new failing test before correction.

- [ ] **Step 1: Confirm which worktree owns the running processes**

```powershell
Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -match 'vite|new-api.*jar|spring-boot:run' } | Select-Object ProcessId,CommandLine
```

Expected: the frontend process command line points to the frontend feature worktree and the backend process points to the backend feature worktree. If either process points elsewhere, stop only that known PID and start from the correct worktree; do not terminate unrelated Node or Java processes.

- [ ] **Step 2: Start the backend from the feature worktree when it is not already running there**

```powershell
mvn.cmd spring-boot:run
```

Run from the backend worktree in a persistent terminal. Expected: Spring Boot starts on the configured backend port and connects to the existing remote database; do not substitute a local MySQL database.

- [ ] **Step 3: Start the frontend from the feature worktree when it is not already running there**

```powershell
npm.cmd run dev -- --host 127.0.0.1 --port 3000
```

Run from the frontend worktree in a persistent terminal. Expected: Vite serves `http://127.0.0.1:3000/` and proxies API requests to the configured backend.

- [ ] **Step 4: Verify both HTTP surfaces before browser claims**

```powershell
Invoke-WebRequest -UseBasicParsing http://127.0.0.1:3000/app/creation-tool
Invoke-WebRequest -UseBasicParsing http://127.0.0.1:8095/actuator/health
```

Expected: both responses return HTTP `200`. If the backend uses a different configured port, read it from the active configuration or process command line rather than guessing.

- [ ] **Step 5: Inspect the authenticated model response without exposing credentials**

In the existing signed-in in-app browser, inspect `GET /api/user/creation-models`. Expected for every returned row:

```text
model is present in an enabled channel
tagName is one of 文本/语音/图片/视频/多模态模型
hasPricing is true
no key, token value, Base URL, or secret is present
```

Compare each displayed workbench dropdown against the response:

```text
生图工作台       only tagName=图片
视频工作台       only tagName=视频
图片反推提示词   only tagName=多模态模型
```

- [ ] **Step 6: Verify token restrictions and empty states**

Switch between available user tokens. Expected: a token model allowlist immediately removes disallowed models, stale selections fall back only to another real allowed model, and a workbench with no matching model shows its empty state.

- [ ] **Step 7: Verify video endpoint failure is closed**

For a returned `视频` model with no recognized `supportedEndpointTypes`, verify the model remains visible, the generate button is disabled, and the page displays `当前渠道未登记可用的视频接口`. Confirm no video POST request occurs.

- [ ] **Step 8: Avoid automatic paid requests**

Do not submit image, video, or reverse-prompt generation during ordinary page verification. Execute at most one minimum-cost real request per workbench only after explicit user approval, then verify the usage log, user ownership, and quota deduction.

- [ ] **Step 9: Record final evidence**

Record backend test count, frontend test count, both build results, HTTP status codes, the observed API tag distribution, and browser dropdown contents in the completion report. If any active priced channel model has a blank or incorrect tag, report the exact model name as a data-configuration issue; do not patch the database automatically.

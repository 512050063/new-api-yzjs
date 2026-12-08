import { ExternalLink, KeyRound, RefreshCw } from 'lucide-react'
import {
  isActiveCreationToken,
  tokenAllowsCreationModel,
  type CreationSession,
} from '../../bridge/creation-tool-api'
import type { CreationPreferences } from '../../bridge/creation-tool-config'

interface CurrentStationConfigPanelProps {
  session: CreationSession
  preferences: CreationPreferences
  runtimeTokenKeyLoaded: boolean
  runtimeTokenSuffix?: string
  tokenError?: string
  onTokenChange: (tokenId: number) => Promise<void>
  onLoadTokenKey: (tokenId: number) => Promise<void>
}

function quotaLabel(value: string): string {
  const number = Number(value)
  return Number.isFinite(number) ? `¥${number.toFixed(2)}` : `¥${value}`
}

export default function CurrentStationConfigPanel({
  session,
  preferences,
  runtimeTokenKeyLoaded,
  runtimeTokenSuffix,
  tokenError,
  onTokenChange,
  onLoadTokenKey,
}: CurrentStationConfigPanelProps) {
  const selectedToken = session.tokens.find((token) => token.id === preferences.tokenId)
  const activeTokens = session.tokens.filter(isActiveCreationToken)
  const visibleModels = session.models.filter((model) => !selectedToken || tokenAllowsCreationModel(selectedToken, model.model))

  return (
    <aside className="creation-station-panel" aria-label="当前中转站配置">
      <div className="creation-panel-heading">
        <div>
          <span className="creation-kicker">当前中转站配置</span>
          <h2>{session.displayName || session.username}</h2>
        </div>
        <span className={`creation-status ${runtimeTokenKeyLoaded ? 'is-ready' : ''}`}>
          {runtimeTokenKeyLoaded ? '令牌就绪' : '等待令牌'}
        </span>
      </div>

      <dl className="creation-account-stats">
        <div title={`${session.quota} 元`}>
          <dt>当前额度</dt>
          <dd>{quotaLabel(session.quota)}</dd>
        </div>
        <div title={`${session.usedQuota} 元`}>
          <dt>已用额度</dt>
          <dd>{quotaLabel(session.usedQuota)}</dd>
        </div>
      </dl>

      <label className="creation-field">
        <span><KeyRound size={15} />使用令牌</span>
        <select
          value={preferences.tokenId ?? ''}
          onChange={(event) => void onTokenChange(Number(event.target.value))}
          disabled={activeTokens.length === 0}
        >
          {activeTokens.length === 0 ? <option value="">暂无可用令牌</option> : null}
          {activeTokens.map((token) => (
            <option key={token.id} value={token.id}>{token.name}</option>
          ))}
        </select>
      </label>

      <div className="creation-token-summary">
        <span>{selectedToken?.name ?? '未选择令牌'}</span>
        <code>{runtimeTokenSuffix ? `••••${runtimeTokenSuffix}` : '密钥未载入'}</code>
      </div>
      {tokenError ? <p className="creation-panel-error">{tokenError}</p> : null}

      <div className="creation-model-list">
        <div className="creation-section-title">
          <span>账号模型</span>
          <strong>{visibleModels.length}</strong>
        </div>
        {visibleModels.length === 0 ? (
          <p className="creation-compact-empty">当前账号没有可用模型</p>
        ) : (
          <ul>
            {visibleModels.map((model) => (
              <li key={model.model}>
                <div>
                  <strong title={model.model}>{model.model}</strong>
                  <span>{model.tagName}</span>
                </div>
                <span className={model.hasPricing ? 'is-priced' : 'is-unpriced'}>
                  {model.hasPricing ? '已定价' : '未定价'}
                </span>
              </li>
            ))}
          </ul>
        )}
      </div>

      <div className="creation-station-actions">
        <button type="button" className="creation-icon-button" title="重新载入令牌" disabled={!preferences.tokenId} onClick={() => preferences.tokenId && void onLoadTokenKey(preferences.tokenId)}>
          <RefreshCw size={16} />
        </button>
        <a href="/app/keys" className="creation-link-button">
          令牌管理 <ExternalLink size={14} />
        </a>
      </div>
    </aside>
  )
}

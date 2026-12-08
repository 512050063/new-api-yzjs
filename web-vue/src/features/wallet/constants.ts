
// ============================================================================
// Wallet Constants
// ============================================================================

import { getEnumLabel } from '@/services/useEnum'

/**
 * Default preset amount multipliers
 * Used to generate quick select amounts based on minimum topup
 */
export const DEFAULT_PRESET_MULTIPLIERS = [1, 5, 10, 30, 50, 100, 300, 500]

/**
 * Get payment method label by code
 * @param code Payment method code
 * @returns Localized payment method label
 */
export function getPaymentMethodLabel(code: number): string {
  return getEnumLabel('PaymentMethod', code)
}

/**
 * Quota conversion rate: 500,000 units = $1
 */
export const QUOTA_PER_DOLLAR = 500000

/**
 * Default discount rate (no discount)
 */
export const DEFAULT_DISCOUNT_RATE = 1.0

/**
 * Default minimum topup amount
 */
export const DEFAULT_MIN_TOPUP = 1

export const loginFormSchema = {
  username: { required: true, min: 1 },
  password: { required: true, min: 8 },
}

export const registerFormSchema = {
  username: { required: true, min: 1 },
  email: {},
  password: { required: true, min: 8, max: 20 },
  confirmPassword: { required: true },
}

export const forgotPasswordFormSchema = {
  email: { required: true, email: true },
}

export const otpFormSchema = {
  otp: { required: true, min: 1 },
}

export const PASSWORD_MIN_LENGTH = 8
export const PASSWORD_MAX_LENGTH = 20
export const OTP_LENGTH = 6
export const BACKUP_CODE_LENGTH = 9
export const BACKUP_CODE_REGEX = /^[A-Z0-9]{4}-[A-Z0-9]{4}$/i
export const OTP_REGEX = /^\d{6}$/

export const EMAIL_VERIFICATION_COUNTDOWN = 30
export const PASSWORD_RESET_COUNTDOWN = 30

export const OAUTH_BIND_STORAGE_KEY = 'oauth:binding:result'

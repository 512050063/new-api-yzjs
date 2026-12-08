
/**
 * 将下划线命名转换为驼峰命名
 * @param str 下划线格式的字符串
 * @returns 驼峰格式的字符串
 */
export function snakeToCamel(str: string): string {
  return str.replace(/_([a-z])/g, (_, char) => char.toUpperCase())
}

/**
 * 将驼峰命名转换为下划线命名
 * @param str 驼峰格式的字符串
 * @returns 下划线格式的字符串
 */
export function camelToSnake(str: string): string {
  return str.replace(/[A-Z]/g, (char) => `_${char.toLowerCase()}`)
}

/**
 * 递归转换对象的键，从下划线命名到驼峰命名
 * @param obj 要转换的对象
 * @returns 转换后的对象
 */
export function convertKeysToCamel(obj: any): any {
  if (Array.isArray(obj)) {
    return obj.map(convertKeysToCamel)
  } else if (obj !== null && typeof obj === 'object') {
    const convertedObj: any = {}
    for (const key in obj) {
      if (Object.prototype.hasOwnProperty.call(obj, key)) {
        const camelKey = snakeToCamel(key)
        convertedObj[camelKey] = convertKeysToCamel(obj[key])
      }
    }
    return convertedObj
  }
  return obj
}

/**
 * 递归转换对象的键，从驼峰命名到下划线命名
 * @param obj 要转换的对象
 * @returns 转换后的对象
 */
export function convertKeysToSnake(obj: any): any {
  if (Array.isArray(obj)) {
    return obj.map(convertKeysToSnake)
  } else if (obj !== null && typeof obj === 'object') {
    const convertedObj: any = {}
    for (const key in obj) {
      if (Object.prototype.hasOwnProperty.call(obj, key)) {
        const snakeKey = camelToSnake(key)
        convertedObj[snakeKey] = convertKeysToSnake(obj[key])
      }
    }
    return convertedObj
  }
  return obj
}


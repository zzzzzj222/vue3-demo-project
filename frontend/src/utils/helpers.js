/**
 * 防抖函数 - 确保在事件触发n秒后才执行，如果n秒内事件重复触发则重新计时
 * @param {Function} func - 要执行的函数
 * @param {number} delay - 延迟时间（毫秒）
 * @returns {Function} - 防抖处理后的函数
 */
export const debounce = (func, delay = 300) => {
  let timeoutId
  
  return function (...args) {
    // 清除之前的定时器
    clearTimeout(timeoutId)
    
    // 设置新的定时器
    timeoutId = setTimeout(() => {
      // 使用apply确保函数的this上下文正确
      func.apply(this, args)
    }, delay)
  }
}

/**
 * 节流函数 - 确保在n秒内最多执行一次函数，避免频繁触发
 * @param {Function} func - 要执行的函数
 * @param {number} limit - 时间限制（毫秒）
 * @returns {Function} - 节流处理后的函数
 */
export const throttle = (func, limit = 300) => {
  let inThrottle
  
  return function (...args) {
    // 如果不在节流状态，则执行函数
    if (!inThrottle) {
      // 立即执行函数
      func.apply(this, args)
      
      // 设置节流状态为true
      inThrottle = true
      
      // 设置定时器，在指定时间后恢复节流状态
      setTimeout(() => {
        inThrottle = false
      }, limit)
    }
  }
}

/**
 * 带尾调用的节流函数 - 确保在时间区间的开始和结束都执行一次函数
 * @param {Function} func - 要执行的函数
 * @param {number} limit - 时间限制（毫秒）
 * @returns {Function} - 节流处理后的函数
 */
export const throttleWithTrailing = (func, limit = 300) => {
  let inThrottle
  let lastFunc
  let lastRan
  
  return function (...args) {
    if (!inThrottle) {
      // 立即执行函数
      func.apply(this, args)
      lastRan = Date.now()
      inThrottle = true
    } else {
      // 取消之前的尾调用
      clearTimeout(lastFunc)
      
      // 设置尾调用，确保在时间区间结束时执行一次
      lastFunc = setTimeout(() => {
        if (Date.now() - lastRan >= limit) {
          func.apply(this, args)
          lastRan = Date.now()
        }
      }, limit - (Date.now() - lastRan))
    }
  }
}

/**
 * 生成唯一ID
 * @returns {string} - 唯一ID字符串
 */
export const generateUniqueId = () => {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

/**
 * 格式化时间
 * @param {Date|number} date - 日期对象或时间戳
 * @param {string} format - 格式化模板
 * @returns {string} - 格式化后的时间字符串
 */
export const formatDate = (date, format = 'YYYY-MM-DD HH:mm:ss') => {
  const d = new Date(date)
  
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}
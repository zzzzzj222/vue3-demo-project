import CryptoJS from 'crypto-js'

// 加密密钥（实际项目中应从环境变量或安全存储中获取）
const SECRET_KEY = 'your-secret-key-here' // 注意：生产环境中应该更安全地存储密钥
const IV = CryptoJS.enc.Utf8.parse('16-byte-iv-here') // 16字节初始化向量

/**
 * 加密数据
 * @param {Object} data - 要加密的数据
 * @returns {string} - 加密后的字符串
 */
export const encryptData = (data) => {
  try {
    // 将数据转换为JSON字符串
    const jsonString = JSON.stringify(data)
    
    // 使用AES-CBC模式加密
    const encrypted = CryptoJS.AES.encrypt(
      jsonString,
      CryptoJS.enc.Utf8.parse(SECRET_KEY),
      {
        iv: IV,
        mode: CryptoJS.mode.CBC,
        padding: CryptoJS.pad.Pkcs7
      }
    )
    
    // 返回Base64编码的密文
    return encrypted.toString()
  } catch (error) {
    console.error('加密数据失败:', error)
    // 加密失败时返回原始数据，避免应用崩溃
    return data
  }
}

/**
 * 解密数据
 * @param {string} encryptedData - 加密的数据字符串
 * @returns {Object} - 解密后的原始数据对象
 */
export const decryptData = (encryptedData) => {
  try {
    // 如果不是字符串，直接返回
    if (typeof encryptedData !== 'string') {
      return encryptedData
    }
    
    // 使用AES-CBC模式解密
    const decrypted = CryptoJS.AES.decrypt(
      encryptedData,
      CryptoJS.enc.Utf8.parse(SECRET_KEY),
      {
        iv: IV,
        mode: CryptoJS.mode.CBC,
        padding: CryptoJS.pad.Pkcs7
      }
    )
    
    // 将解密后的内容转换回UTF8字符串
    const decryptedString = decrypted.toString(CryptoJS.enc.Utf8)
    
    // 解析JSON字符串为对象
    return JSON.parse(decryptedString)
  } catch (error) {
    console.error('解密数据失败:', error)
    // 解密失败时返回原始数据
    return encryptedData
  }
}

/**
 * 哈希函数 - 用于密码等敏感信息的单向加密
 * @param {string} text - 要哈希的文本
 * @returns {string} - 哈希后的字符串
 */
export const hashText = (text) => {
  return CryptoJS.SHA256(text).toString()
}
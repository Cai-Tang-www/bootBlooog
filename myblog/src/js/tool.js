// 常用工具函数，任意 vue 文件引入后均可使用

// 判断变量是否为 undefined
function undefined(i) {
  if ('undefined' === typeof i) {
    return true
  } else {
    return false
  }
}

// 判断字符串是否为空（null、undefined、只有空格都算空）
function nullOrBlank(str) {
  if (str === null || str === undefined) {
    return true
  }
  if (typeof str !== 'string') {
    return false
  }
  return str.replace(/\s/g, '').length === 0
}

// 判断对象是否为空：null、undefined、空字符串、空数组、空对象都算空
function nullOrBlankOrBlank(o) {
  if (o === null || o === undefined) {
    return true
  }
  if (typeof o === 'string') {
    return o.trim().length === 0
  }
  if (Array.isArray(o)) {
    return o.length === 0
  }
  if (typeof o === 'object') {
    return Object.keys(o).length === 0
  }
  return false
}

// 把日期字符串按指定格式转换
function dateFormat(dateString, format) {
  try {
    let date = new Date(dateString)
    if ('yyyy-MM-dd' == format) {
      let dateFormat = date.getFullYear() + '-'
      dateFormat += date.getMonth() + 1 + '-'
      dateFormat += date.getDate()
      return dateFormat
    } else {
      return '无此格式！'
    }
  } catch (e) {
    return '格式转换错误！'
  }
}

export {
  // 此处声明外部可调用的方法，未在此处声明的方法，外部无法调用
  undefined,
  nullOrBlank,
  nullOrBlankOrBlank,
  dateFormat
}

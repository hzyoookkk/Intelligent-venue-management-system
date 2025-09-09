import axios from "axios";
import {ElMessage} from "element-plus";

// 设置axios默认配置
axios.defaults.baseURL = 'http://localhost:8080';

const defaultError =() => ElMessage.error('发生了一些错误，请联系管理员');
const defaultFailure = (message) => ElMessage.warning( message);
function post(url, data,success,failure=defaultFailure,error=defaultError) {
  const headers = {};
  let requestData = data;
  
  // 如果数据是FormData，让浏览器自动设置Content-Type
  if (data instanceof FormData) {
    // FormData会自动设置正确的Content-Type
    requestData = data;
  } else if (data instanceof URLSearchParams) {
    // 对于URLSearchParams，使用form格式
    headers["Content-Type"] = "application/x-www-form-urlencoded";
    requestData = data;
  } else if (typeof data === 'object' && data !== null) {
    // 对于普通对象，使用JSON格式
    headers["Content-Type"] = "application/json";
    requestData = data;
  } else {
    // 对于其他类型，使用form格式
    headers["Content-Type"] = "application/x-www-form-urlencoded";
  }
  
  return axios.post(url, requestData,{
      headers: headers,
      withCredentials: true
  }).then(({data}) => {
      if(data.success !== false && data.data !== undefined)
          success(data.data,data.status);
      else
          failure(data.message,data.status);
    }).catch(err => {
        // 处理HTTP错误响应
        if (err.response && err.response.data) {
            // 如果服务器返回了错误信息，使用failure回调
            failure(err.response.data.message || '请求失败', err.response.status);
        } else {
            // 网络错误或其他错误，使用error回调
            error(err);
        }
    })
}

function get(url, params, success, failure=defaultFailure, error=defaultError) {
    // 如果params是函数，说明没有传递params参数，需要调整参数位置
    if (typeof params === 'function') {
        error = failure || defaultError;
        failure = success || defaultFailure;
        success = params;
        params = {};
    }
    
    return axios.get(url, {
        params: params,
        withCredentials: true
    }).then(({data}) => {
        if(data.success !== false && data.data !== undefined)
            success(data.data,data.status);
        else
            failure(data.message,data.status);
    }).catch(err => {
        // 处理HTTP错误响应
        if (err.response && err.response.data) {
            // 如果服务器返回了错误信息，使用failure回调
            failure(err.response.data.message || '请求失败', err.response.status);
        } else {
            // 网络错误或其他错误，使用error回调
            error(err);
        }
    })
}

function put(url, data, success, failure=defaultFailure, error=defaultError) {
    const headers = {};
    // 如果数据是FormData，让浏览器自动设置Content-Type
    if (!(data instanceof FormData)) {
        headers["Content-Type"] = "application/json";
    }
    
    return axios.put(url, data, {
        headers: headers,
        withCredentials: true
    }).then(({data}) => {
        if(data.success !== false && data.data !== undefined)
            success(data.data, data.status);
        else
            failure(data.message, data.status);
    }).catch(err => {
        // 处理HTTP错误响应
        if (err.response && err.response.data) {
            // 如果服务器返回了错误信息，使用failure回调
            failure(err.response.data.message || '请求失败', err.response.status);
        } else {
            // 网络错误或其他错误，使用error回调
            error(err);
        }
    })
}

function del(url, success, failure=defaultFailure, error=defaultError) {
    return axios.delete(url, {
        withCredentials: true
    }).then(({data}) => {
        if(data.success !== false && data.data !== undefined)
            success(data.data, data.status);
        else
            failure(data.message, data.status);
    }).catch(err => {
        // 处理HTTP错误响应
        if (err.response && err.response.data) {
            // 如果服务器返回了错误信息，使用failure回调
            failure(err.response.data.message || '请求失败', err.response.status);
        } else {
            // 网络错误或其他错误，使用error回调
            error(err);
        }
    })
}

export {post, get, put, del}
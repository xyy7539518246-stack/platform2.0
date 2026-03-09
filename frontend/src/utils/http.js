import request from './request'

export function get(url, params = {}, config = {}) {
  return request({
    url,
    method: 'get',
    params,
    ...config
  })
}

export function post(url, data = {}, config = {}) {
  return request({
    url,
    method: 'post',
    data,
    ...config
  })
}

export function put(url, data = {}, config = {}) {
  return request({
    url,
    method: 'put',
    data,
    ...config
  })
}

export function del(url, params = {}, config = {}) {
  return request({
    url,
    method: 'delete',
    params,
    ...config
  })
}
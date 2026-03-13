// src/api/exercise.js
import request from '@/utils/request';

/**
 * 获取动作列表（分页）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页条数
 * @param {string} [params.name] - 动作名称（可选，模糊查询）
 * @param {string} [params.targetMuscle] - 目标肌群（可选，精确查询）
 * @param {number} [params.difficulty] - 难度等级（可选）
 * @returns {Promise}
 */
export const getExerciseActionList = (params) => {
  return request({
    url: '/exercise-action/list',
    method: 'GET',
    params
  });
};

/**
 * 获取动作详情
 * @param {number|string} id - 动作 ID
 * @returns {Promise}
 */
export const getExerciseActionDetail = (id) => {
  return request({
    url: `/exercise-action/${id}`,
    method: 'GET'
  });
};

/**
 * 按目标肌群查询动作
 * @param {string} targetMuscle - 目标肌群名称
 * @returns {Promise}
 */
export const getExerciseActionByMuscle = (targetMuscle) => {
  return request({
    url: '/exercise-action/by-muscle',
    method: 'GET',
    params: { targetMuscle }
  });
};

/**
 * 创建动作（管理员）
 * @param {Object} data - 动作数据
 * @returns {Promise}
 */
export const createExerciseAction = (data) => {
  return request({
    url: '/exercise-action',
    method: 'POST',
    data
  });
};

/**
 * 更新动作（管理员）
 * @param {Object} data - 动作数据（必须包含 actionId）
 * @returns {Promise}
 */
export const updateExerciseAction = (data) => {
  return request({
    url: '/exercise-action',
    method: 'PUT',
    data
  });
};

/**
 * 删除动作（管理员）
 * @param {number|string} id - 动作 ID
 * @returns {Promise}
 */
export const deleteExerciseAction = (id) => {
  return request({
    url: `/exercise-action/${id}`,
    method: 'DELETE'
  });
};

/**
 * 更新动作状态（启用/禁用）（管理员）
 * @param {number|string} actionId - 动作 ID
 * @param {string} status - 状态值（如 'ENABLED', 'DISABLED'）
 * @returns {Promise}
 */
export const updateExerciseStatus = (actionId, status) => {
  return request({
    url: `/exercise-action/status`,
    method: 'PUT',
    data: { actionId, status }
  });
};
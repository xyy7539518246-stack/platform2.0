import request from '../utils/request';

/**
 * 获取饮食计划列表（分页）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页条数
 * @param {string} [params.dietName] - 计划名称（可选）
 * @param {string} [params.mealType] - 餐型（可选）
 * @param {number} [params.fitnessPlanId] - 健身计划 ID（可选）
 * @returns {Promise}
 */
export const getDietPlanList = (params) => {
  return request({
    url: '/diet-plan/page',
    method: 'GET',
    params
  });
};

/**
 * 获取饮食计划详情
 * @param {number|string} id - 饮食计划 ID
 * @returns {Promise}
 */
export const getDietPlanDetail = (id) => {
  return request({
    url: `/diet-plan/${id}`,
    method: 'GET'
  });
};

/**
 * 创建饮食计划
 * @param {Object} data - 饮食计划数据
 * @returns {Promise}
 */
export const createDietPlan = (data) => {
  return request({
    url: '/diet-plan',
    method: 'POST',
    data
  });
};

/**
 * 更新饮食计划
 * @param {Object} data - 饮食计划数据（包含 dietId）
 * @returns {Promise}
 */
export const updateDietPlan = (data) => {
  return request({
    url: '/diet-plan',
    method: 'PUT',
    data
  });
};

/**
 * 删除饮食计划
 * @param {number|string} id - 饮食计划 ID
 * @returns {Promise}
 */
export const deleteDietPlan = (id) => {
  return request({
    url: `/diet-plan/${id}`,
    method: 'DELETE'
  });
};

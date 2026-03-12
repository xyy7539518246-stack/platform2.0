import request from '../utils/request';

/**
 * 获取动作列表（分页）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页条数
 * @param {string} [params.name] - 动作名称（可选）
 * @param {string} [params.targetMuscle] - 目标肌群（可选）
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
 * 创建动作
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
 * 更新动作
 * @param {Object} data - 动作数据（包含 actionId）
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
 * 删除动作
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
 * 按难度查询动作
 * @param {number} difficulty - 难度等级（1-初级/2-中级/3-高级）
 * @returns {Promise}
 */
export const getExerciseActionByDifficulty = (difficulty) => {
    return request({
        url: '/exercise-action/by-difficulty',
        method: 'GET',
        params: { difficulty }
    });
};

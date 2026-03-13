// src/api/fitness.js
import request from '../utils/request';

// 1. 健身计划个性化生成接口
export const generateFitnessPlan = (data) => {
  return request({
    url: '/fitnessplan/auto-generate',
    method: 'POST',
    data
  });
};

// 2. 用户列表查询自己健身计划接口
export const getMyPlanList = (params) => {
  return request({
    url: '/fitnessplan/list',
    method: 'GET',
    params
  });
};

// 3. 查询单个健身计划接口
export const getPlanDetail = (planId) => {
  return request({
    url: `/fitnessplan/${planId}`,
    method: 'GET'
  });
};

// 4. 用户删除自己健身计划接口（已修复路径错误：fitness → fitnessplan）
export const deletePlan = (planId) => {
  return request({
    url: `/fitnessplan/delete/${planId}`, // 修正后的正确路径
    method: 'DELETE'
  });
};

// 5. 用户健身计划打卡接口
export const checkInPlan = (planId) => {
  return request({
    url: `/fitnessplan/check-in/${planId}`,
    method: 'POST'
  });
};
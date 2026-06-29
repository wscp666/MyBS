package com.example.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.Result;
import com.example.mapper.TimeConfigMapper;
import com.example.pojo.TimeConfig;
import com.example.services.TimeConfigService;
import org.springframework.stereotype.Service;

@Service
public class TimeConfigServiceImpl extends ServiceImpl<TimeConfigMapper, TimeConfig> implements TimeConfigService {

    @Override
    public IPage<TimeConfig> getTimeConfigList(Integer pageNum, Integer pageSize) {
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<TimeConfig> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<TimeConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(TimeConfig::getType)
                   .orderByDesc(TimeConfig::getId);

        IPage<TimeConfig> timeConfigPage = this.page(page, queryWrapper);

        return timeConfigPage;
    }

    @Override
    public Result addTimeConfig(TimeConfig timeConfig) {
        try {
            if (timeConfig.getCampus() == null || timeConfig.getCampus().trim().isEmpty()) {
                return Result.error("校区不能为空");
            }
            
            if (timeConfig.getType() == null) {
                return Result.error("类型不能为空");
            }
            
            if (timeConfig.getStartTime() == null) {
                return Result.error("开始时间不能为空");
            }
            
            if (timeConfig.getEndTime() == null) {
                return Result.error("结束时间不能为空");
            }
            
            if (timeConfig.getStartTime().isAfter(timeConfig.getEndTime()) || 
                timeConfig.getStartTime().equals(timeConfig.getEndTime())) {
                return Result.error("开始时间必须小于结束时间");
            }
            
            if (timeConfig.getBeginDate() != null && timeConfig.getEndDate() != null) {
                if (timeConfig.getBeginDate().isAfter(timeConfig.getEndDate())) {
                    return Result.error("开始日期必须小于或等于结束日期");
                }
            }
            
            if (timeConfig.getMaxDaily() == null) {
                timeConfig.setMaxDaily(0);
            }
            
            if (timeConfig.getActualCapacity() == null) {
                timeConfig.setActualCapacity(0);
            }
            
            if (timeConfig.getStatus() == null) {
                timeConfig.setStatus(1);
            }
            
            boolean success = this.save(timeConfig);
            
            if (success) {
                return Result.success("新增成功");
            } else {
                return Result.error("新增失败");
            }
        } catch (Exception e) {
            return Result.error("新增失败：" + e.getMessage());
        }
    }

    @Override
    public Result updateTimeConfig(TimeConfig timeConfig) {
        try {
            if (timeConfig.getId() == null) {
                return Result.error("ID不能为空");
            }
            
            TimeConfig existConfig = this.getById(timeConfig.getId());
            if (existConfig == null) {
                return Result.error("时段配置不存在");
            }
            
            if (timeConfig.getStartTime() != null && timeConfig.getEndTime() != null) {
                if (timeConfig.getStartTime().isAfter(timeConfig.getEndTime()) || 
                    timeConfig.getStartTime().equals(timeConfig.getEndTime())) {
                    return Result.error("开始时间必须小于结束时间");
                }
            }
            
            Integer newType = timeConfig.getType() != null ? timeConfig.getType() : existConfig.getType();
            
            if (newType == 1 && (existConfig.getType() == 2 || existConfig.getType() == 3)) {
                com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<TimeConfig> updateWrapper = 
                    new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
                updateWrapper.eq("id", timeConfig.getId());
                
                if (timeConfig.getCampus() != null) {
                    updateWrapper.set("campus", timeConfig.getCampus());
                }
                updateWrapper.set("type", newType);
                
                if (timeConfig.getStartTime() != null) {
                    updateWrapper.set("start_time", timeConfig.getStartTime());
                }
                if (timeConfig.getEndTime() != null) {
                    updateWrapper.set("end_time", timeConfig.getEndTime());
                }
                if (timeConfig.getMaxDaily() != null) {
                    updateWrapper.set("max_daily", timeConfig.getMaxDaily());
                }
                if (timeConfig.getActualCapacity() != null) {
                    updateWrapper.set("actual_capacity", timeConfig.getActualCapacity());
                }
                if (timeConfig.getStatus() != null) {
                    updateWrapper.set("status", timeConfig.getStatus());
                }
                if (timeConfig.getAdminId() != null) {
                    updateWrapper.set("admin_id", timeConfig.getAdminId());
                }
                
                updateWrapper.set("begin_date", null);
                updateWrapper.set("end_date", null);
                
                boolean success = this.update(updateWrapper);
                
                if (success) {
                    return Result.success("修改成功");
                } else {
                    return Result.error("修改失败");
                }
            } else {
                if (timeConfig.getBeginDate() != null && timeConfig.getEndDate() != null) {
                    if (timeConfig.getBeginDate().isAfter(timeConfig.getEndDate())) {
                        return Result.error("开始日期必须小于或等于结束日期");
                    }
                }
                
                if (timeConfig.getCampus() != null) {
                    existConfig.setCampus(timeConfig.getCampus());
                }
                if (timeConfig.getType() != null) {
                    existConfig.setType(timeConfig.getType());
                }
                if (timeConfig.getStartTime() != null) {
                    existConfig.setStartTime(timeConfig.getStartTime());
                }
                if (timeConfig.getEndTime() != null) {
                    existConfig.setEndTime(timeConfig.getEndTime());
                }
                if (timeConfig.getMaxDaily() != null) {
                    existConfig.setMaxDaily(timeConfig.getMaxDaily());
                }
                if (timeConfig.getActualCapacity() != null) {
                    existConfig.setActualCapacity(timeConfig.getActualCapacity());
                }
                if (timeConfig.getStatus() != null) {
                    existConfig.setStatus(timeConfig.getStatus());
                }
                if (timeConfig.getBeginDate() != null) {
                    existConfig.setBeginDate(timeConfig.getBeginDate());
                }
                if (timeConfig.getEndDate() != null) {
                    existConfig.setEndDate(timeConfig.getEndDate());
                }
                if (timeConfig.getAdminId() != null) {
                    existConfig.setAdminId(timeConfig.getAdminId());
                }
                
                boolean success = this.updateById(existConfig);
                
                if (success) {
                    return Result.success("修改成功");
                } else {
                    return Result.error("修改失败");
                }
            }
        } catch (Exception e) {
            return Result.error("修改失败：" + e.getMessage());
        }
    }

    @Override
    public Result deleteTimeConfig(Integer id) {
        try {
            if (id == null) {
                return Result.error("ID不能为空");
            }
            
            TimeConfig existConfig = this.getById(id);
            if (existConfig == null) {
                return Result.error("时段配置不存在");
            }
            
            boolean success = this.removeById(id);
            
            if (success) {
                return Result.success("删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}

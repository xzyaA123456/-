package com.ttms.controller;

import com.ttms.entity.Studio;
import com.ttms.service.StudioService;
import com.ttms.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/StudioServlet")
@RequiredArgsConstructor
@CrossOrigin
public class StudioController {

    private final StudioService studioService;

    @PostMapping
    public Result<?> action(@RequestParam String action,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) Long id,
                            @RequestParam(required = false) String introduction,
                            @RequestParam(required = false) Integer rowCount,
                            @RequestParam(required = false) Integer colCount,
                            @RequestParam(required = false) Integer status) {
        switch (action) {
            case "list":
                List<Studio> studios = studioService.list(name);
                return Result.success(studios);
            case "get":
                if (id != null) {
                    return Result.success(studioService.getById(id));
                }
                return Result.error("ID不能为空");
            case "add":
                if (name != null && studioService.existsByName(name, null)) {
                    return Result.error(10001, "演出厅名称已存在");
                }
                Studio addStudio = new Studio();
                addStudio.setName(name);
                addStudio.setIntroduction(introduction);
                if (rowCount != null) addStudio.setRowCount(rowCount);
                if (colCount != null) addStudio.setColCount(colCount);
                addStudio.setStatus(status != null ? status : 1);
                if (studioService.add(addStudio)) {
                    return Result.success("添加成功");
                }
                return Result.error("添加失败");
            case "update":
                if (name != null && studioService.existsByName(name, id)) {
                    return Result.error(10001, "演出厅名称已存在");
                }
                Studio updateStudio = new Studio();
                updateStudio.setId(id);
                updateStudio.setName(name);
                updateStudio.setIntroduction(introduction);
                if (rowCount != null) updateStudio.setRowCount(rowCount);
                if (colCount != null) updateStudio.setColCount(colCount);
                if (status != null) updateStudio.setStatus(status);
                if (studioService.update(updateStudio)) {
                    return Result.success("更新成功");
                }
                return Result.error("更新失败");
            case "delete":
                if (studioService.delete(id)) {
                    return Result.success("删除成功");
                }
                return Result.error("删除失败");
            default:
                return Result.error("未知操作");
        }
    }
}

package cn.edu.seig.vibemusic.controller;

import cn.edu.seig.vibemusic.model.entity.EsSong;
import cn.edu.seig.vibemusic.model.entity.EsSongRelatedInfo;
import cn.edu.seig.vibemusic.result.PageResult;
import cn.edu.seig.vibemusic.result.Result;
import cn.edu.seig.vibemusic.service.EsSongService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 搜索歌曲管理Controller
 */
@Slf4j
@RestController
//@Tag(name = "EsSongController", description = "搜索歌曲管理")
@RequestMapping("/esSong")
public class EsSongController {

    @Autowired
    private EsSongService esSongService;

//    @Operation(summary = "导入所有数据库中歌曲到ES")
    @PostMapping("/importAll")
    public Result<Integer> importAllList() {
        try {
            int count = esSongService.importAll();
            return Result.success("成功导入 " + count + " 首歌曲", count);
        } catch (Exception e) {
            log.error("导入歌曲到ES失败: ", e);
            return Result.error("导入失败: " + e.getMessage());
        }
    }

//    @Operation(summary = "根据id删除歌曲")
    @GetMapping("/delete/{id}")
    public Result<Object> delete(@PathVariable Long id) {
        try {
            esSongService.delete(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            log.error("删除歌曲失败: ", e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }

//    @Operation(summary = "根据id批量删除歌曲")
    @PostMapping("/delete/batch")
    public Result<Object> deleteBatch(@RequestParam("ids") List<Long> ids) {
        try {
            esSongService.delete(ids);
            return Result.success("批量删除成功");
        } catch (Exception e) {
            log.error("批量删除歌曲失败: ", e);
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

//    @Operation(summary = "根据id创建歌曲")
    @PostMapping("/create/{id}")
    public Result<EsSong> create(@PathVariable Long id) {
        try {
            EsSong esSong = esSongService.create(id);
            if (esSong != null) {
                return Result.success("创建成功", esSong);
            } else {
                return Result.error("创建失败");
            }
        } catch (Exception e) {
            log.error("创建歌曲失败: ", e);
            return Result.error("创建失败: " + e.getMessage());
        }
    }

//    @Operation(summary = "简单搜索")
    @GetMapping("/search/simple")
    public Result<PageResult<EsSong>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "0") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            Page<EsSong> esSongPage = esSongService.search(keyword, pageNum, pageSize);
            PageResult<EsSong> pageResult = new PageResult<>(
                    esSongPage.getTotalElements(),
                    esSongPage.getContent()
            );
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("搜索歌曲失败: ", e);
            return Result.error("搜索失败: " + e.getMessage());
        }
    }

//    @Operation(summary = "综合搜索、筛选、排序")
    @GetMapping("/search")
    public Result<PageResult<EsSong>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long artistId,
            @RequestParam(required = false) String style,
            @RequestParam(required = false, defaultValue = "0") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "0") Integer sort // 排序方式: 0->按相关度；1->按发行时间从新到旧；2->按歌曲名称A-Z；3->按歌手名称A-Z"
    ) {
        try {
            Page<EsSong> esSongPage = esSongService.search(keyword, artistId, pageNum, pageSize, sort);
            PageResult<EsSong> pageResult = new PageResult<>(
                    esSongPage.getTotalElements(),
                    esSongPage.getContent()
            );
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("综合搜索歌曲失败: ", e);
            return Result.error("搜索失败: " + e.getMessage());
        }
    }

//    @Operation(summary = "根据歌曲id推荐相关歌曲")
    @GetMapping("/recommend/{id}")
    public Result<PageResult<EsSong>> recommend(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "0") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        try {
            Page<EsSong> esSongPage = esSongService.recommend(id, pageNum, pageSize);
            PageResult<EsSong> pageResult = new PageResult<>(
                    esSongPage.getTotalElements(),
                    esSongPage.getContent()
            );
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("推荐歌曲失败: ", e);
            return Result.error("推荐失败: " + e.getMessage());
        }
    }

//    @Operation(summary = "获取搜索的相关歌手、风格及专辑信息")
//    @GetMapping("/search/relate")
//    public Result<EsSongRelatedInfo> searchRelatedInfo(
//            @RequestParam(required = false) String keyword) {
//        try {
//            EsSongRelatedInfo relatedInfo = esSongService.searchRelatedInfo(keyword);
//            return Result.success(relatedInfo);
//        } catch (Exception e) {
//            log.error("获取搜索相关信息失败: ", e);
//            return Result.error("获取失败: " + e.getMessage());
//        }
//    }
}

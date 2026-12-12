package com.jt.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.jt.common.vo.SysResult;
import com.jt.web.service.SearchService;


@Controller
public class SearchController {

    @Autowired
    private SearchService searchService;

    @RequestMapping("search")
    public ModelAndView search(@RequestParam("q") String keyWords,
            @RequestParam(value = "page", defaultValue = "1") Integer page) {
        ModelAndView mv = new ModelAndView("search");
        
        SysResult taotaoResult = this.searchService.search(keyWords, page);
        mv.addObject("itemList", taotaoResult.getData());
        
        Integer total = Integer.valueOf(taotaoResult.getMsg());
        Integer pages = (total - 1 + searchService.SEARCH_TAOTAO_COUNT) / searchService.SEARCH_TAOTAO_COUNT;
        mv.addObject("pages", pages);
        mv.addObject("page", page);
        
        // 本地运行容器（Jetty/Tomcat 8+）默认按 UTF-8 解析查询串，无需再做 ISO-8859-1 转码
        mv.addObject("query", keyWords);
        return mv;
    }

}

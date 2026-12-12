<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%--
	根路径欢迎页：访问 / 时由 welcome-file 命中本文件，
	再转发到 Spring MVC 的首页（IndexController 映射 index，对应 /index.html），
	避免 Jetty DefaultServlet 在找不到实体 index.html 时返回目录列表。
--%>
<jsp:forward page="/index.html" />

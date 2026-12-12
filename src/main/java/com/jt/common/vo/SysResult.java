package com.jt.common.vo;

import java.util.List;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 本地 Mock：对齐原 jt-common 的 SysResult 数据结构（status / msg / data）。
 */
public class SysResult {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Integer status;

    private String msg;

    private Object data;

    public SysResult() {
    }

    public SysResult(Integer status, String msg, Object data) {
        this.status = status;
        this.msg = msg;
        this.data = data;
    }

    public static SysResult ok() {
        return new SysResult(200, "OK", null);
    }

    public static SysResult ok(Object data) {
        return new SysResult(200, "OK", data);
    }

    public static SysResult build(Integer status, String msg) {
        return new SysResult(status, msg, null);
    }

    public static SysResult build(Integer status, String msg, Object data) {
        return new SysResult(status, msg, data);
    }

    /**
     * 将 json 解析为单对象结果
     */
    public static SysResult formatToPojo(String jsonData, Class<?> clazz) {
        try {
            JsonNode node = MAPPER.readTree(jsonData);
            SysResult result = new SysResult();
            result.setStatus(node.has("status") ? node.get("status").asInt() : 200);
            result.setMsg(node.has("msg") ? node.get("msg").asText() : "OK");
            JsonNode dataNode = node.get("data");
            if (dataNode != null && !dataNode.isNull()) {
                result.setData(clazz == null ? dataNode.toString() : MAPPER.treeToValue(dataNode, clazz));
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("解析 json 失败：" + jsonData, e);
        }
    }

    /**
     * 将 json 解析为列表结果，总数放在 msg 中
     */
    @SuppressWarnings("unchecked")
    public static SysResult formatToList(String jsonData, Class<?> clazz) {
        try {
            JsonNode node = MAPPER.readTree(jsonData);
            SysResult result = new SysResult();
            result.setStatus(node.has("status") ? node.get("status").asInt() : 200);
            result.setMsg(node.has("msg") ? node.get("msg").asText() : "OK");
            JsonNode dataNode = node.get("data");
            if (dataNode != null && dataNode.isArray()) {
                JavaType type = MAPPER.getTypeFactory().constructCollectionType(List.class, clazz);
                result.setData(MAPPER.treeToValue(dataNode, type));
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("解析 json 失败：" + jsonData, e);
        }
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}

package com.jt.common.vo;

import java.util.List;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 本地 Mock：对齐原 jt-common 的 EasyUIResult 数据结构（total / rows）。
 */
public class EasyUIResult {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Integer total;

    private List<?> rows;

    public EasyUIResult() {
    }

    public EasyUIResult(Integer total, List<?> rows) {
        this.total = total;
        this.rows = rows;
    }

    /**
     * 将 json 解析为加表格数据，兼容 {rows:[]} 与 {data:[]} 两种结构
     */
    @SuppressWarnings("unchecked")
    public static EasyUIResult formatToList(String jsonData, Class<?> clazz) {
        try {
            JsonNode node = MAPPER.readTree(jsonData);
            EasyUIResult result = new EasyUIResult();
            if (node.has("total")) {
                result.setTotal(node.get("total").asInt());
            }
            JsonNode rowsNode = node.has("rows") ? node.get("rows") : node.get("data");
            if (rowsNode != null && rowsNode.isArray()) {
                JavaType type = MAPPER.getTypeFactory().constructCollectionType(List.class, clazz);
                result.setRows((List<Object>) MAPPER.treeToValue(rowsNode, type));
                if (result.getTotal() == null) {
                    result.setTotal(rowsNode.size());
                }
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("解析 json 失败：" + jsonData, e);
        }
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public List<?> getRows() {
        return rows;
    }

    public void setRows(List<?> rows) {
        this.rows = rows;
    }
}

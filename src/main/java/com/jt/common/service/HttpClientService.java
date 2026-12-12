package com.jt.common.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jt.common.vo.EasyUIResult;
import com.jt.common.vo.SysResult;
import com.jt.manage.pojo.Content;
import com.jt.manage.pojo.ItemDesc;
import com.jt.manage.pojo.ItemParamItem;
import com.jt.web.pojo.Item;
import com.jt.web.pojo.Order;
import com.jt.web.pojo.User;

/**
 * 本地 Mock：替代原 jt-common 中基于 HttpClient 的远程调用实现。
 * 不发起真实网络请求，按 url 返回构造好的假数据，让前台页面在没有后端微服务的情况下也能跑通。
 */
@Service
public class HttpClientService {

    private static final Logger LOGGER = LoggerFactory.getLogger(HttpClientService.class);

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String[] TITLES = { "京东京造 全棉四件套 1.8m床", "京东京造 智能马桶盖 即热式",
            "京东京造 铝合金行李箱 20英寸", "京东京造 蓝牙耳机 主动降噪", "京东京造 便携榨汁杯 400ml",
            "京东京造 护颈记忆枕 慢回弹", "京东京造 304不锈钢保温杯", "京东京造 无线充电器 15W" };

    private static final String[] SELL_POINTS = { "自营好物 / 顺丰包邮", "7天无理由退货", "爆款直降 / 限时抢购",
            "品质保障 / 极速发货" };

    public String doGet(String url) throws Exception {
        return mockResult(url);
    }

    public String doPost(String url, Map<String, String> params) throws Exception {
        return mockResult(url);
    }

    public String doPost(String url, Map<String, String> params, String charset) throws Exception {
        return mockResult(url);
    }

    public String doPostJson(String url, String json) throws Exception {
        return mockResult(url);
    }

    private String mockResult(String url) throws Exception {
        LOGGER.info("[Mock HttpClient] 拦截请求：{}", url);
        if (url == null) {
            return MAPPER.writeValueAsString(SysResult.ok());
        }
        // 商品详情描述
        if (url.contains("/item/query/item/desc/")) {
            return MAPPER.writeValueAsString(SysResult.ok(mockItemDesc(parseId(url))));
        }
        // 商品规格参数
        if (url.contains("/item/param/item/query/")) {
            return MAPPER.writeValueAsString(SysResult.ok(mockItemParam(parseId(url))));
        }
        // 商品基本信息
        if (url.contains("/item/query/")) {
            return MAPPER.writeValueAsString(SysResult.ok(mockItem(parseId(url))));
        }
        // 首页广告位 / 快报
        if (url.contains("/content/query/list")) {
            return mockContentList(url);
        }
        // 搜索
        if (url.contains("/search")) {
            return MAPPER.writeValueAsString(SysResult.build(200, "56", mockItems(20)));
        }
        // 单点登录
        if (url.contains("/user/login")) {
            return MAPPER.writeValueAsString(SysResult.ok("MOCK-TICKET-" + System.currentTimeMillis()));
        }
        if (url.contains("/user/register")) {
            return MAPPER.writeValueAsString(SysResult.ok());
        }
        if (url.contains("/user/query/")) {
            return MAPPER.writeValueAsString(SysResult.ok(mockUser()));
        }
        // 订单：创建返回订单号，查询返回订单对象
        if (url.contains("/order/create")) {
            return MAPPER.writeValueAsString(SysResult.ok("MOCK-ORDER-" + System.currentTimeMillis()));
        }
        if (url.contains("/order/query/")) {
            return MAPPER.writeValueAsString(mockOrder());
        }
        return MAPPER.writeValueAsString(SysResult.ok());
    }

    private Long parseId(String url) {
        String id = url.substring(url.lastIndexOf('/') + 1);
        StringBuilder sb = new StringBuilder();
        for (char c : id.toCharArray()) {
            if (!Character.isDigit(c)) {
                break;
            }
            sb.append(c);
        }
        return sb.length() == 0 ? 1L : Long.valueOf(sb.toString());
    }

    private Item mockItem(Long id) {
        Item item = new Item();
        item.setId(id);
        item.setTitle("京东京造 全棉四件套 1.8m床 亲肤透气 灰蓝");
        item.setSellPoint("自营好物 / 顺丰包邮 / 7天无理由退货");
        item.setPrice(699900L);
        item.setNum(999);
        item.setBarcode("6946608221234");
        item.setImage("images/defaultImgs/1.jpg,images/defaultImgs/2.jpg,images/defaultImgs/3.jpg,images/defaultImgs/4.jpg,images/defaultImgs/5.jpg");
        item.setCid(560L);
        item.setStatus(1);
        item.setCreated(new Date());
        item.setUpdated(new Date());
        return item;
    }

    private List<Item> mockItems(int size) {
        List<Item> items = new ArrayList<Item>(size);
        for (int i = 0; i < size; i++) {
            Item item = new Item();
            item.setId((long) (i + 1));
            item.setTitle(TITLES[i % TITLES.length] + " 第" + (i + 1) + "款");
            item.setSellPoint(SELL_POINTS[i % SELL_POINTS.length]);
            item.setPrice(99900L + i * 10000L);
            item.setNum(100 + i);
            item.setBarcode("694660822" + (1000 + i));
            item.setImage("images/defaultImgs/" + (i % 16 + 1) + ".jpg,images/defaultImgs/" + (i % 16 + 2) + ".jpg");
            item.setCid(560L + i);
            item.setStatus(1);
            item.setCreated(new Date());
            item.setUpdated(new Date());
            items.add(item);
        }
        return items;
    }

    private ItemDesc mockItemDesc(Long itemId) {
        ItemDesc itemDesc = new ItemDesc();
        itemDesc.setItemId(itemId);
        itemDesc.setItemDesc("<p>【本地 Mock 数据】这是一段商品描述：100% 全棉面料，亲肤透气，适合 1.8m 床，支持机洗。</p>"
                + "<p>当前页面数据由 jt-web 内置的 Mock 层生成，未连接 manage.jt.com 等后端服务。</p>");
        itemDesc.setCreated(new Date());
        itemDesc.setUpdated(new Date());
        return itemDesc;
    }

    private ItemParamItem mockItemParam(Long itemId) {
        ItemParamItem itemParamItem = new ItemParamItem();
        itemParamItem.setId(itemId);
        itemParamItem.setItemId(itemId);
        itemParamItem.setParamData("[{\"group\":\"主体\",\"params\":[{\"k\":\"品牌\",\"v\":\"京东京造\"},"
                + "{\"k\":\"型号\",\"v\":\"JT-2024\"},{\"k\":\"产地\",\"v\":\"中国大陆\"}]},"
                + "{\"group\":\"规格\",\"params\":[{\"k\":\"适用床尺寸\",\"v\":\"1.8m床\"},"
                + "{\"k\":\"面料\",\"v\":\"100%全棉\"}]}]");
        itemParamItem.setCreated(new Date());
        itemParamItem.setUpdated(new Date());
        return itemParamItem;
    }

    private String mockContentList(String url) throws Exception {
        boolean isNews = url.contains("categoryId=11");
        int size = isNews ? 8 : 6;
        List<Content> contents = new ArrayList<Content>(size);
        for (int i = 0; i < size; i++) {
            Content content = new Content();
            content.setId((long) (i + 1));
            content.setCategoryId(isNews ? 11L : 9L);
            content.setTitle(isNews ? "京淘快报：本地 Mock 新闻第 " + (i + 1) + " 条" : "本地 Mock 广告位 " + (i + 1));
            content.setSubTitle("");
            content.setUrl("#");
            content.setPic("images/defaultImgs/" + (i % 16 + 1) + ".jpg");
            content.setCreated(new Date());
            content.setUpdated(new Date());
            contents.add(content);
        }
        return MAPPER.writeValueAsString(new EasyUIResult(size, contents));
    }

    private User mockUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("mockuser");
        user.setPhone("13800000000");
        user.setEmail("mock@jt.com");
        user.setCreated(new Date());
        user.setUpdated(new Date());
        return user;
    }

    private Order mockOrder() {
        Order order = new Order();
        order.setOrderId("MOCK-ORDER-" + System.currentTimeMillis());
        order.setPayment("6999.00");
        order.setPaymentType(2);
        order.setPostFee("0.00");
        order.setStatus(1);
        order.setBuyerNick("mockuser");
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());
        return order;
    }
}

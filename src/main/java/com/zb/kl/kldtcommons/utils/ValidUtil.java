package com.zb.kl.kldtcommons.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLUnvalid;
import com.zb.kl.kldtcommons.types.BaseObject;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.OriginType;
import com.zb.kl.kldtcommons.utils.response.R;
import com.zb.kl.kldtcommons.utils.response.RC;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 校验类，孪生体模型、数字模型校验
 *
 * @author qianyue
 * @since 2024-02-27
 */
@Slf4j
public class ValidUtil {

    /**
     * 校验模型的属性是否完整，模型的值是否达到初步预期
     * @param clazz 模型类型，TwinningDefinition.class | AspectDefinition.class
     * @param dataObj 模型json
     * @param ignoreSet 可忽略校验的属性集
     * @return 校验结果和提示
     */
    public static R<Object> valid(Class<?> clazz, JSONObject dataObj, Set<String> ignoreSet) {
        R<Object> resp = validKey(clazz, dataObj, ignoreSet);
        return !RC.SUCCESS.getCode().equals(resp.getCode()) ? resp : validValue(dataObj);
    }

    /**
     * 校验模型的属性是否完整
     * @param clazz 模型类型，TwinningDefinition.class | AspectDefinition.class
     * @param dataObj 模型json
     * @param ignoreSet 可忽略校验的属性集
     * @return 校验结果和提示
     */
    public static R<Object> validKey(Class<?> clazz, JSONObject dataObj, Set<String> ignoreSet) {
        if (ignoreSet == null) {
            ignoreSet = new HashSet<>();
            ignoreSet.add("code");
            ignoreSet.add("iconUrl");
            ignoreSet.add("showName");
            ignoreSet.add("log");
            ignoreSet.add("classLoader");
            ignoreSet.add("extraInfos");
            ignoreSet.add("centre");
            ignoreSet.add("displayName");
            ignoreSet.add("digitalSystemCode");
            ignoreSet.add("category");
            ignoreSet.add("entityReferences");
            ignoreSet.add("lineages");
            ignoreSet.add("version");
        }
        List<Field> fieldList = new ArrayList<>();
        while (clazz != Object.class) {
            Field[] fields = clazz.getDeclaredFields();
            for (Field field : fields) {
                if (!field.isAnnotationPresent(KLUnvalid.class)) {
                    fieldList.add(field);
                }
            }
//            fieldList.addAll(Arrays.asList(fields));
            clazz = clazz.getSuperclass();
        }
        Set<String> keySet = dataObj.keySet();
        System.out.println("-- " + clazz.getTypeName());
        System.out.println(keySet);
        for (Field f : fieldList) {
            if (ignoreSet.contains(f.getName())) {
                continue;
            }
            if (dataObj.get(f.getName()) instanceof JSONArray && dataObj.getJSONArray(f.getName()).size() == 0) {
                log.info("<不做处理>属性存在空数组！[" + f.getName() + "]");
                continue;
            }
            if (!keySet.contains(f.getName())) {
                return R.failure(RC.FAILED.getCode(), "属性不存在！[" + f.getDeclaringClass().getSimpleName() + "." + f.getName() + "]");
            }
            Type type = f.getGenericType();
            if (type instanceof ParameterizedType) {
                Type actualType = ((ParameterizedType) type).getActualTypeArguments()[0];
                System.out.println("泛型第一个参数 -> " + actualType.getTypeName());
                if (!(actualType instanceof BaseObject)) {
                    continue;
                }
                try {
                    Class<?> actualClass = Class.forName(actualType.getTypeName());
                    Object value = dataObj.get(f.getName());
                    JSONObject subDataObj;
                    if (value instanceof JSONArray) {
                        JSONArray array = ((JSONArray) value);
                        subDataObj = array.size() > 0 ? array.getJSONObject(0) : new JSONObject();
                    } else {
                        subDataObj = (JSONObject) value;
                    }
                    R<Object> resp = validKey(actualClass, subDataObj, ignoreSet);
                    if (!RC.SUCCESS.getCode().equals(resp.getCode())) {
                        return resp;
                    }
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                    return R.failure(RC.FAILED.getCode(), "类型不存在！[" + actualType.getTypeName() + "]");
                }
            }
        }
        return R.success();
    }

    /**
     * 校验模型的值是否达到初步预期
     * @param dataObj 模型json
     * @return 校验结果和提示
     */
    public static R<Object> validValue(JSONObject dataObj) {
        // id不能为空
        String id = dataObj.getString("id");
        if (StrUtil.isEmpty(id)) {
            return R.failure(RC.FAILED.getCode(), "模型id[id]不能为空！");
        }
        // name不能为空
        String name = dataObj.getString("name");
        if (StrUtil.isEmpty(name)) {
            return R.failure(RC.FAILED.getCode(), "模型名称[name]不能为空！");
        }
        // skeleton不能为空
//        String skeleton = dataObj.getString("skeleton");
//        if (StrUtil.isEmpty(skeleton)) {
//            return R.failure(RC.FAILED.getCode(), "模型骨架[skeleton]不能为空！");
//        }
//        try {
//            // skeleton不能脱离内部骨架
//            Class<?> clazz = Class.forName(skeleton);
//        } catch (ClassNotFoundException e) {
//            return R.failure(RC.FAILED.getCode(), "模型骨架[skeleton]错误！");
//        }
        // modelType不能为空
        String modelTypeStr = dataObj.getString("modelType");
        if (StrUtil.isEmpty(modelTypeStr)) {
            return R.failure(RC.FAILED.getCode(), "模型类型[modelType]不能为空！");
        }
        ModelType modelType;
        try {
            // modelType必须为已知固定类型
            modelType = ModelType.valueOf(modelTypeStr);
        } catch (IllegalArgumentException e) {
            return R.failure(RC.FAILED.getCode(), "模型类型[modelType]的值错误！");
        }
        if (ModelType.DigitalTwin == modelType) {
            // 若模型为孪生体模型，则parentId不能为空
            String parentIdStr = dataObj.getString("parentId");
            if (StrUtil.isEmpty(parentIdStr)) {
                return R.failure(RC.FAILED.getCode(), "孪生体模型父id[parentId]不能为空！");
            }
            // propertyBindings集合中各元素name不能重复
            boolean flag = validRepetitionValue(dataObj.getJSONArray("propertyBindings"), "name");
            if (flag) {
                return R.failure(RC.FAILED.getCode(), "模型属性[propertyBindings]内不能存在重复名字的元素！");
            }
        }
        // originType不能为空
        String originTypeStr = dataObj.getString("originType");
        if (StrUtil.isEmpty(originTypeStr)) {
            return R.failure(RC.FAILED.getCode(), "来源类型[originType]不能为空！");
        }
        OriginType originType;
        try {
            // originType必须为已知固定类型
            originType = OriginType.valueOf(originTypeStr);
        } catch (IllegalArgumentException e) {
            return R.failure(RC.FAILED.getCode(), "来源类型[originType]的值错误！");
        }
        // version不能为空
//        String version = dataObj.getString("version");
//        if (StrUtil.isEmpty(version)) {
//            return R.failure(RC.FAILED.getCode(), "模型版本号[version]不能为空！");
//        }
        JSONArray serviceArr = dataObj.getJSONArray("services");
        if (serviceArr == null) {
            return R.failure(RC.FAILED.getCode(), "模型属性[services]不能是null！");
        }
        JSONArray serviceImplArr = dataObj.getJSONArray("serviceImplementations");
        if (serviceImplArr == null) {
            return R.failure(RC.FAILED.getCode(), "模型属性[serviceImplementations]不能是null！");
        }
        // services和serviceImplementations大小保持一致
        if (serviceArr.size() != serviceImplArr.size()) {
            return R.failure(RC.FAILED.getCode(), "模型属性[services、serviceImplementations]大小不一致！");
        }
        // properties集合中各元素name不能重复
        boolean flag = validRepetitionValue(dataObj.getJSONArray("properties"), "name");
        if (flag) {
            return R.failure(RC.FAILED.getCode(), "模型属性[properties]内不能存在重复名字的元素！");
        }
        // services集合中各元素name不能重复
        flag = validRepetitionValue(dataObj.getJSONArray("services"), "name");
        if (flag) {
            return R.failure(RC.FAILED.getCode(), "模型属性[services]内不能存在重复名字的元素！");
        }
        // serviceImplementations集合中各元素name不能重复
        flag = validRepetitionValue(dataObj.getJSONArray("serviceImplementations"), "name");
        if (flag) {
            return R.failure(RC.FAILED.getCode(), "模型属性[serviceImplementations]内不能存在重复名字的元素！");
        }

        return R.success();
    }

    private static boolean validRepetitionValue(JSONArray dataArr, String key) {
        Set<String> valueSet = new HashSet<>();
        for (int i = 0; i < dataArr.size(); i++) {
            JSONObject obj = dataArr.getJSONObject(i);
            valueSet.add(obj.getString(key));
        }
        return dataArr.size() != valueSet.size();
    }

    private static boolean validNotNull(JSONArray dataArr, String key) {
        return false;
    }

    public static void main(String[] args) {
//        String text = "{\"id\":\"DigitalTwin-2\",\"originType\":\"UserDef\",\"serviceImplementations\":[{\"description\":\"获取父节点\",\"name\":\"getParent\",\"processType\":\"java\"},{\"description\":\"Set current property value and timestamp for a property\",\"name\":\"SetPropertyValue\",\"processType\":\"java\"},{\"description\":\"Get template name of the thing\",\"name\":\"GetTemplate\",\"processType\":\"java\"},{\"description\":\"设置数字模型参数\",\"name\":\"getIntPropertyValue\",\"processType\":\"java\"},{\"description\":\"设置数字模型参数\",\"name\":\"getFloPropertyValue\",\"processType\":\"java\"},{\"description\":\"设置数字模型参数\",\"name\":\"getDouPropertyValue\",\"processType\":\"java\"},{\"description\":\"获取父节点的所有服务\",\"name\":\"parentService\",\"processType\":\"java\"},{\"description\":\"求和\",\"name\":\"sumAspectProp\",\"processType\":\"java\"},{\"description\":\"设置数字模型参数\",\"name\":\"setAspectProp\",\"processType\":\"java\"},{\"description\":\"求和\",\"extraInfos\":{\"code\":\"result = thiz.sumAspectProp() + thiz.getDouPropertyValue({\\\"aspect\\\":\\\"aspect2_2\\\", \\\"prop\\\":\\\"doubleProp\\\"})+ thiz.getFloPropertyValue({\\\"aspect\\\":\\\"aspect2_3\\\", \\\"prop\\\":\\\"floatProp\\\" });\"},\"name\":\"sumAll\",\"processType\":\"js\"}],\"description\":\"孪生体\",\"services\":[{\"description\":\"获取父节点\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"getParent\",\"results\":{\"dataType\":\"STRING\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[]},{\"description\":\"Set current property value and timestamp for a property\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"SetPropertyValue\",\"results\":{\"dataType\":\"NOTHING\",\"description\":\"result\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"propertyName\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Aspect model Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspectPropName\",\"order\":0},{\"dataType\":\"TIMESTAMP\",\"description\":\"Timestamp in milliseconds that defaults to the current time of the server\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"timestamp\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property value\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"value\",\"order\":0}]},{\"description\":\"Get template name of the thing\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"GetTemplate\",\"results\":{\"dataType\":\"STRING\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[]},{\"description\":\"设置数字模型参数\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"getIntPropertyValue\",\"results\":{\"dataType\":\"INT\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"属性名称\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspect\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"prop\",\"order\":0}]},{\"description\":\"设置数字模型参数\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"getFloPropertyValue\",\"results\":{\"dataType\":\"FLOAT\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"属性名称\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspect\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"prop\",\"order\":0}]},{\"description\":\"设置数字模型参数\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"getDouPropertyValue\",\"results\":{\"dataType\":\"DOUBLE\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"属性名称\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspect\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"prop\",\"order\":0}]},{\"description\":\"获取父节点的所有服务\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"parentService\",\"results\":{\"dataType\":\"NOTHING\",\"description\":\"result\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[]},{\"description\":\"求和\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"sumAspectProp\",\"results\":{\"dataType\":\"DOUBLE\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[]},{\"description\":\"设置数字模型参数\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"setAspectProp\",\"results\":{\"dataType\":\"NOTHING\",\"description\":\"result\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"属性名称\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspect\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"prop\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"value\",\"order\":0}]},{\"isLocalOnly\":true,\"description\":\"求和\",\"modelType\":\"Unknown\",\"resultSchema\":\"\",\"lastModifiedTimestamp\":0,\"extraInfos\":{},\"name\":\"sumAll\",\"category\":\"\",\"results\":{\"dataType\":\"DOUBLE\",\"description\":\"\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"sumResult\",\"order\":0},\"parameters\":[]}],\"modelType\":\"DigitalTwin\",\"parentId\":\"DigitalTwin\",\"version\":\"V1\",\"lastModifiedTimestamp\":123456789,\"skeleton\":\"com.zb.kl.kldtcommons.skeleton.DigitalTwin1\",\"propertyBindings\":[{\"aspectId\":\"Aspect-2\",\"description\":\"数字模型2\",\"name\":\"aspect2\"},{\"aspectId\":\"Aspect-2\",\"description\":\"数字模型2\",\"name\":\"aspect2_2\"},{\"aspectId\":\"Aspect-3\",\"description\":\"数字模型3\",\"name\":\"aspect2_3\"}],\"name\":\"twinbody2\",\"iconUrl\":\"iconUrl\",\"properties\":[{\"dataType\":\"STRING\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"DigitalTwin name\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"isPersistent\":false,\"name\":\"name\",\"order\":0},{\"dataType\":\"STRING\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"DigitalTwin display name\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"isPersistent\":false,\"name\":\"displayName\",\"order\":0},{\"dataType\":\"STRING\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"DigitalTwin description\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"isPersistent\":false,\"name\":\"description\",\"order\":0},{\"dataType\":\"STRING\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"Parent name of the DigitalTwin\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"isPersistent\":false,\"name\":\"parentName\",\"order\":0},{\"dataType\":\"ASPECT\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"属性1\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"sourceType\":\"DigitalTwin\",\"isPersistent\":false,\"name\":\"aspect1\",\"sourceName\":\"DigitalTwin1\",\"order\":0},{\"dataType\":\"ASPECT\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"属性2\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"sourceType\":\"DigitalTwin\",\"isPersistent\":false,\"name\":\"aspect2\",\"sourceName\":\"DigitalTwin1\",\"order\":0},{\"dataType\":\"ASPECT\",\"isLocalOnly\":true,\"isLogged\":true,\"description\":\"属性2\",\"isPrivate\":true,\"extraInfos\":{},\"isReadOnly\":true,\"extraInfoCollection\":{},\"sourceType\":\"DigitalTwin\",\"isPersistent\":true,\"name\":\"aspect2_2\",\"sourceName\":\"twinbody2\",\"order\":0},{\"dataType\":\"ASPECT\",\"isLocalOnly\":true,\"isLogged\":true,\"description\":\"属性3\",\"isPrivate\":true,\"extraInfos\":{},\"isReadOnly\":true,\"extraInfoCollection\":{},\"sourceType\":\"DigitalTwin\",\"isPersistent\":true,\"name\":\"aspect2_3\",\"sourceName\":\"twinbody2\",\"order\":0}]}";
//        String text = "{\"id\":\"DigitalTwin-2\",\"originType\":\"UserDef\",\"serviceImplementations\":[{\"description\":\"获取父节点\",\"name\":\"getParent\",\"processType\":\"java\"},{\"description\":\"Set current property value and timestamp for a property\",\"name\":\"getParent\",\"processType\":\"java\"},{\"description\":\"Get template name of the thing\",\"name\":\"GetTemplate\",\"processType\":\"java\"},{\"description\":\"设置数字模型参数\",\"name\":\"getIntPropertyValue\",\"processType\":\"java\"},{\"description\":\"设置数字模型参数\",\"name\":\"getFloPropertyValue\",\"processType\":\"java\"},{\"description\":\"设置数字模型参数\",\"name\":\"getDouPropertyValue\",\"processType\":\"java\"},{\"description\":\"获取父节点的所有服务\",\"name\":\"parentService\",\"processType\":\"java\"},{\"description\":\"求和\",\"name\":\"sumAspectProp\",\"processType\":\"java\"},{\"description\":\"设置数字模型参数\",\"name\":\"setAspectProp\",\"processType\":\"java\"},{\"description\":\"求和\",\"extraInfos\":{\"code\":\"result = thiz.sumAspectProp() + thiz.getDouPropertyValue({\\\"aspect\\\":\\\"aspect2_2\\\", \\\"prop\\\":\\\"doubleProp\\\"})+ thiz.getFloPropertyValue({\\\"aspect\\\":\\\"aspect2_3\\\", \\\"prop\\\":\\\"floatProp\\\" });\"},\"name\":\"sumAll\",\"processType\":\"js\"}],\"description\":\"孪生体\",\"services\":[{\"description\":\"获取父节点\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"getParent\",\"results\":{\"dataType\":\"STRING\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[]},{\"description\":\"Set current property value and timestamp for a property\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"SetPropertyValue\",\"results\":{\"dataType\":\"NOTHING\",\"description\":\"result\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"propertyName\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Aspect model Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspectPropName\",\"order\":0},{\"dataType\":\"TIMESTAMP\",\"description\":\"Timestamp in milliseconds that defaults to the current time of the server\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"timestamp\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property value\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"value\",\"order\":0}]},{\"description\":\"Get template name of the thing\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"GetTemplate\",\"results\":{\"dataType\":\"STRING\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[]},{\"description\":\"设置数字模型参数\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"getIntPropertyValue\",\"results\":{\"dataType\":\"INT\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"属性名称\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspect\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"prop\",\"order\":0}]},{\"description\":\"设置数字模型参数\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"getFloPropertyValue\",\"results\":{\"dataType\":\"FLOAT\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"属性名称\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspect\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"prop\",\"order\":0}]},{\"description\":\"设置数字模型参数\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"getDouPropertyValue\",\"results\":{\"dataType\":\"DOUBLE\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"属性名称\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspect\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"prop\",\"order\":0}]},{\"description\":\"获取父节点的所有服务\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"parentService\",\"results\":{\"dataType\":\"NOTHING\",\"description\":\"result\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[]},{\"description\":\"求和\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"sumAspectProp\",\"results\":{\"dataType\":\"DOUBLE\",\"description\":\"template\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[]},{\"description\":\"设置数字模型参数\",\"modelType\":\"Unknown\",\"lastModifiedTimestamp\":0,\"name\":\"setAspectProp\",\"results\":{\"dataType\":\"NOTHING\",\"description\":\"result\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"result\",\"order\":0},\"parameters\":[{\"dataType\":\"STRING\",\"description\":\"属性名称\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"aspect\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"prop\",\"order\":0},{\"dataType\":\"STRING\",\"description\":\"Property name\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"value\",\"order\":0}]},{\"isLocalOnly\":true,\"description\":\"求和\",\"modelType\":\"Unknown\",\"resultSchema\":\"\",\"lastModifiedTimestamp\":0,\"extraInfos\":{},\"name\":\"sumAll\",\"category\":\"\",\"results\":{\"dataType\":\"DOUBLE\",\"description\":\"\",\"extraInfos\":{},\"extraInfoCollection\":{},\"name\":\"sumResult\",\"order\":0},\"parameters\":[]}],\"modelType\":\"DigitalTwin\",\"parentId\":\"DigitalTwin\",\"version\":\"V1\",\"lastModifiedTimestamp\":123456789,\"skeleton\":\"com.zb.kl.kldtcommons.skeleton.DigitalTwin1\",\"propertyBindings\":[{\"aspectId\":\"Aspect-2\",\"description\":\"数字模型2\",\"name\":\"aspect2\"},{\"aspectId\":\"Aspect-2\",\"description\":\"数字模型2\",\"name\":\"aspect2_2\"},{\"aspectId\":\"Aspect-3\",\"description\":\"数字模型3\",\"name\":\"aspect2_3\"}],\"name\":\"twinbody2\",\"iconUrl\":\"iconUrl\",\"properties\":[{\"dataType\":\"STRING\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"DigitalTwin name\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"isPersistent\":false,\"name\":\"name\",\"order\":0},{\"dataType\":\"STRING\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"DigitalTwin display name\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"isPersistent\":false,\"name\":\"displayName\",\"order\":0},{\"dataType\":\"STRING\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"DigitalTwin description\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"isPersistent\":false,\"name\":\"description\",\"order\":0},{\"dataType\":\"STRING\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"Parent name of the DigitalTwin\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"isPersistent\":false,\"name\":\"parentName\",\"order\":0},{\"dataType\":\"ASPECT\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"属性1\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"sourceType\":\"DigitalTwin\",\"isPersistent\":false,\"name\":\"aspect1\",\"sourceName\":\"DigitalTwin1\",\"order\":0},{\"dataType\":\"ASPECT\",\"isLocalOnly\":false,\"isLogged\":false,\"description\":\"属性2\",\"isPrivate\":false,\"extraInfos\":{},\"isReadOnly\":false,\"extraInfoCollection\":{},\"sourceType\":\"DigitalTwin\",\"isPersistent\":false,\"name\":\"aspect2\",\"sourceName\":\"DigitalTwin1\",\"order\":0},{\"dataType\":\"ASPECT\",\"isLocalOnly\":true,\"isLogged\":true,\"description\":\"属性2\",\"isPrivate\":true,\"extraInfos\":{},\"isReadOnly\":true,\"extraInfoCollection\":{},\"sourceType\":\"DigitalTwin\",\"isPersistent\":true,\"name\":\"aspect2_2\",\"sourceName\":\"twinbody2\",\"order\":0},{\"dataType\":\"ASPECT\",\"isLocalOnly\":true,\"isLogged\":true,\"description\":\"属性3\",\"isPrivate\":true,\"extraInfos\":{},\"isReadOnly\":true,\"extraInfoCollection\":{},\"sourceType\":\"DigitalTwin\",\"isPersistent\":true,\"name\":\"aspect2_3\",\"sourceName\":\"twinbody2\",\"order\":0}]}";
        String text = "{\"name\":\"testmodel01\",\"showName\":\"testmodel01\",\"description\":\"testmodel01222233\",\"id\":\"05729ae3539a4e1eaa29b8af4a0a0408\",\"code\":null,\"skeleton\":null,\"modelType\":\"AspectModel\",\"originType\":\"UserDef\",\"lastModifiedTimestamp\":1709883121747,\"classLoader\":null,\"version\":\"V1\",\"iconUrl\":null,\"centre\":null,\"properties\":[{\"name\":\"modelParam1\",\"showName\":null,\"description\":\"param1\",\"dataType\":\"int\",\"extraInfos\":{\"maxLength\":10,\"maxValue\":null,\"minValue\":null,\"defaultValue\":null},\"order\":1,\"extraInfoCollection\":{},\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"sourceName\":null,\"sourceType\":null,\"defaultValue\":null},{\"name\":\"modelParam2\",\"showName\":null,\"description\":\"modelParam2\",\"dataType\":\"long\",\"extraInfos\":{\"maxLength\":10,\"maxValue\":null,\"minValue\":null,\"defaultValue\":null},\"order\":2,\"extraInfoCollection\":{},\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"sourceName\":null,\"sourceType\":null,\"defaultValue\":null}],\"services\":[],\"serviceImplementations\":[],\"category\":\"自定义模型\",\"digitalSystemCode\":null}";
        JSONObject obj = JSON.parseObject(text);
        R<Object> resp = valid(AspectDefinition.class, obj, null);
        System.out.println(resp);

//        ModelType modelType = ModelType.valueOf("DigitalTwin");
//        System.out.println(modelType);
//        System.out.println(modelType == ModelType.DigitalTwin);

//        JSONArray arr = new JSONArray();
//        JSONObject obj1 = new JSONObject();
//        obj1.put("name", "name");
//        arr.add(obj1);
//        JSONObject obj2 = new JSONObject();
//        obj2.put("name", "name1");
//        arr.add(obj2);
//        System.out.println(validRepetitionValue(arr, "name"));
    }
}

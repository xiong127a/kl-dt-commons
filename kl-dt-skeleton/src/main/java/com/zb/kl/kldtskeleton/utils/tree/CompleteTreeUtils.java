package com.zb.kl.kldtskeleton.utils.tree;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 完整树节点工具类（包含构建方法）
 */
public class CompleteTreeUtils {


    // ========== 构建方法 ==========
    
    /**
     * 从平面列表构建树结构（基于parentId关系）
     * @param items 平面列表
     * @param rootId 根节点ID
     * @param <T> 节点类型
     * @return 构建好的树根节点
     */
    public static <T extends TreeNodes<T>> T buildTree(List<T> items, String rootId) {
        if (items == null || items.isEmpty()) {
            return null;
        }

        // 创建节点映射表
        Map<String, T> nodeMap = items.stream()
                .collect(Collectors.toMap(TreeNodes::getId, Function.identity()));

        // 判断是否为空白字符串（包括null、""、"  "等）
        boolean isRootIdBlank = rootId == null || rootId.trim().isEmpty();

        // 构建树结构
        for (T node : items) {
            String nodeId = node.getId();
            String parentId = node.getParentId();
            boolean isParentBlank = parentId == null || parentId.trim().isEmpty();

            // 判断当前节点是否是根节点
            boolean isRootNode;
            if (isRootIdBlank) {
                // 如果rootId是空白，则parentId是空白的节点都是根节点
                isRootNode = isParentBlank;
            } else {
                // 否则只有id匹配rootId的节点是根节点
                isRootNode = rootId.equals(nodeId);
            }

            if (isRootNode) {
                continue; // 跳过根节点
            }

            // 处理父节点（允许parentId是空白字符串）
            if (!isParentBlank) {
                T parent = nodeMap.get(parentId);
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(node);
                }
            }
        }

        // 返回根节点
        if (isRootIdBlank) {
            // 查找第一个parentId是空白的节点作为根节点
            return items.stream()
                    .filter(node -> {
                        String parentId = node.getParentId();
                        return parentId == null || parentId.trim().isEmpty();
                    })
                    .findFirst()
                    .orElse(null);
        } else {
            return nodeMap.get(rootId);
        }
    }


    /**
     * 从嵌套结构构建树（深度优先）
     * @param root 根节点数据
     * @param childrenGetter 获取子节点的方法
     * @param childrenSetter 设置子节点的方法
     * @param <T> 节点类型
     * @return 构建好的树
     */
    public static <T> T buildTreeDFS(T root, Function<T, List<T>> childrenGetter, 
                                   ChildrenSetter<T> childrenSetter) {
        if (root == null) {
            return null;
        }

        List<T> children = childrenGetter.apply(root);
        if (children != null && !children.isEmpty()) {
            for (T child : children) {
                buildTreeDFS(child, childrenGetter, childrenSetter);
            }
            childrenSetter.setChildren(root, children);
        }

        return root;
    }

    /**
     * 从嵌套结构构建树（广度优先）
     */
    public static <T> T buildTreeBFS(T root, Function<T, List<T>> childrenGetter, 
                                    ChildrenSetter<T> childrenSetter) {
        if (root == null) {
            return null;
        }

        Queue<T> queue = new LinkedList<>();
        queue.offer(root);

        while (!queue.isEmpty()) {
            T node = queue.poll();
            List<T> children = childrenGetter.apply(node);
            
            if (children != null && !children.isEmpty()) {
                childrenSetter.setChildren(node, children);
                queue.addAll(children);
            }
        }

        return root;
    }

    @FunctionalInterface
    public interface ChildrenSetter<T> {
        void setChildren(T parent, List<T> children);
    }

    // ========== 基本查询方法 ==========
    
    /**
     * 获取直接子节点列表（不递归）
     */
    public static <T extends TreeNodes<T>> List<T> getDirectChildren(T currentNode) {
        return currentNode != null && currentNode.getChildren() != null ? 
            new ArrayList<>(currentNode.getChildren()) : 
            Collections.emptyList();
    }

    /**
     * 获取子节点列表（支持递归查询）
     */
    public static <T extends TreeNodes<T>> List<T> getChildren(T currentNode, boolean recursive) {
        if (currentNode == null) {
            return Collections.emptyList();
        }
        return recursive ? getAllDescendants(currentNode) : getDirectChildren(currentNode);
    }
    
    /**
     * 获取直接父节点（需要从根节点开始查找）
     */
    public static <T extends TreeNodes<T>> T getDirectParent(T currentNode, T root) {
        if (currentNode == null || root == null || currentNode.equals(root)) {
            return null;
        }
        
        for (T child : getDirectChildren(root)) {
            if (child.equals(currentNode)) {
                return root;
            }
            T parent = getDirectParent(currentNode, child);
            if (parent != null) {
                return parent;
            }
        }
        return null;
    }

    // ========== 扩展查询方法 ==========
    
    /**
     * 获取所有后代节点（递归）
     */
    public static <T extends TreeNodes<T>> List<T> getAllDescendants(T node) {
        List<T> descendants = new ArrayList<>();
        collectDescendants(node, descendants);
        return descendants;
    }
    
    private static <T extends TreeNodes<T>> void collectDescendants(T node, List<T> result) {
        if (node.getChildren() != null) {
            for (T child : node.getChildren()) {
                result.add(child);
                collectDescendants(child, result);
            }
        }
    }

    /**
     * 获取所有祖先节点（从父节点到根节点）
     */
    public static <T extends TreeNodes<T>> List<T> getAncestors(T node, T root) {
        List<T> ancestors = new ArrayList<>();
        T parent = getDirectParent(node, root);
        while (parent != null) {
            ancestors.add(parent);
            parent = getDirectParent(parent, root);
        }
        return ancestors;
    }

    /**
     * 获取从当前节点到根节点的精确路径
     * @param currentNode 当前节点
     * @param root 根节点
     * @param <T> 节点类型
     * @return 从当前节点到根节点的有序列表（当前节点在前，根节点在后）
     */
    public static <T extends TreeNodes<T>> List<T> getCurrentNodeToRoot(T currentNode, T root) {
        List<T> path = new ArrayList<>();
        if (currentNode == null || root == null) {
            return path;
        }

        T node = currentNode;
        while (node != null) {
            path.add(node);
            if (node.equals(root)) {
                break;
            }
            node = getDirectParent(node, root);
        }

        // 验证路径是否完整
        if (path.isEmpty() || !path.get(path.size()-1).equals(root)) {
            return Collections.emptyList();
        }

        return path;
    }

    /**
     * 获取从当前节点到根节点的精确路径 （根节点在前，当前节点在后）
     */
    public static <T extends TreeNodes<T>> List<T> getPathToRoot(T currentNode, T root) {
        LinkedList<T> path = new LinkedList<>();
        T node = currentNode;
        while (node != null && !node.equals(root)) {
            path.addFirst(node);
            node = getDirectParent(node, root);
        }
        if (node != null) {
            path.addFirst(root);
        }
        return path;
    }

    /**
     * 获取节点深度（根节点为0）
     */
    public static <T extends TreeNodes<T>> int getDepth(T node, T root) {
        if (node == null || root == null) return -1;
        if (node.equals(root)) return 0;
        T parent = getDirectParent(node, root);
        return parent != null ? 1 + getDepth(parent, root) : -1;
    }

    /**
     * 获取树的高度（最大深度）
     */
    public static <T extends TreeNodes<T>> int getTreeHeight(T root) {
        if (root == null) return -1;
        if (root.getChildren() == null || root.getChildren().isEmpty()) return 0;
        
        int maxHeight = 0;
        for (T child : root.getChildren()) {
            maxHeight = Math.max(maxHeight, getTreeHeight(child));
        }
        return maxHeight + 1;
    }

    // ========== 遍历方法 ==========
    
    /**
     * 深度优先遍历（前序遍历）
     */
    public static <T extends TreeNodes<T>> List<T> depthFirstTraversal(T root) {
        List<T> result = new ArrayList<>();
        if (root != null) {
            dfsTraversal(root, result);
        }
        return result;
    }
    
    private static <T extends TreeNodes<T>> void dfsTraversal(T node, List<T> result) {
        result.add(node);
        if (node.getChildren() != null) {
            for (T child : node.getChildren()) {
                dfsTraversal(child, result);
            }
        }
    }

    /**
     * 广度优先遍历（层级遍历）
     */
    public static <T extends TreeNodes<T>> List<T> breadthFirstTraversal(T root) {
        List<T> result = new ArrayList<>();
        if (root == null) return result;
        
        Queue<T> queue = new LinkedList<>();
        queue.offer(root);
        
        while (!queue.isEmpty()) {
            T node = queue.poll();
            result.add(node);
            if (node.getChildren() != null) {
                queue.addAll(node.getChildren());
            }
        }
        return result;
    }

    // ========== 判断方法 ==========
    
    /**
     * 判断是否是叶子节点
     */
    public static <T extends TreeNodes<T>> boolean isLeaf(T node) {
        return node != null && (node.getChildren() == null || node.getChildren().isEmpty());
    }

    /**
     * 判断是否是根节点
     */
    public static <T extends TreeNodes<T>> boolean isRoot(T node, T root) {
        return node != null && node.equals(root);
    }

    /**
     * 判断两个节点是否在同一路径上
     */
    public static <T extends TreeNodes<T>> boolean isOnSamePath(T node1, T node2, T root) {
        if (node1 == null || node2 == null) return false;
        return isAncestor(node1, node2, root) || isAncestor(node2, node1, root);
    }

    /**
     * 判断是否是祖先节点
     */
    public static <T extends TreeNodes<T>> boolean isAncestor(T ancestor, T descendant, T root) {
        if (ancestor == null || descendant == null) return false;
        T parent = getDirectParent(descendant, root);
        while (parent != null) {
            if (parent.equals(ancestor)) return true;
            parent = getDirectParent(parent, root);
        }
        return false;
    }

    // ========== 操作类方法 ==========
    
    /**
     * 查找树中满足条件的节点
     */
    public static <T extends TreeNodes<T>> List<T> findNodes(T root, Predicate<T> predicate) {
        List<T> result = new ArrayList<>();
        if (root != null) {
            findNodesRecursive(root, predicate, result);
        }
        return result;
    }
    
    private static <T extends TreeNodes<T>> void findNodesRecursive(T node, Predicate<T> predicate, List<T> result) {
        if (predicate.test(node)) {
            result.add(node);
        }
        if (node.getChildren() != null) {
            for (T child : node.getChildren()) {
                findNodesRecursive(child, predicate, result);
            }
        }
    }

    /**
     * 计算树中节点总数
     */
    public static <T extends TreeNodes<T>> int countNodes(T root) {
        if (root == null) return 0;
        int count = 1;
        if (root.getChildren() != null) {
            for (T child : root.getChildren()) {
                count += countNodes(child);
            }
        }
        return count;
    }

    /**
     * 查找树中第一个满足条件的节点
     */
    public static <T extends TreeNodes<T>> T findFirstNode(T root, Predicate<T> predicate) {
        if (root == null) return null;
        if (predicate.test(root)) return root;
        if (root.getChildren() != null) {
            for (T child : root.getChildren()) {
                T found = findFirstNode(child, predicate);
                if (found != null) return found;
            }
        }
        return null;
    }


    public static List<Map<String, Object>> flattenNodes(List<Map<String, Object>> nodes) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (nodes == null || nodes.isEmpty()) {
            return result;
        }

        for (Map<String, Object> node : nodes) {
            if(CollectionUtils.isEmpty(node)){
                continue;
            }
            Map<String, Object> flattenedNode = new HashMap<>();
            flattenedNode.put("id", node.get("id"));
            flattenedNode.put("name", node.get("name"));
            flattenedNode.put("code", node.get("code"));
            flattenedNode.put("parentId", node.get("parentId"));
            flattenedNode.put("type", node.get("type"));

            result.add(flattenedNode);

            if (node.containsKey("children")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> children = (List<Map<String, Object>>) node.get("children");
                result.addAll(flattenNodes(children));
            }
        }

        return result;
    }


     static ObjectMapper mapper = new ObjectMapper();

    /**
     * 只取想要的节点集合
     * @param list
     * @return
     */
    public static List<Nodes> getResultNodeList( List<Nodes> list){
        List<Nodes> result=new ArrayList<>();
        if(CollectionUtils.isEmpty(list)){
            return result;
        }
        list.forEach(node ->{
            String string = node.toString();
            if(StrUtil.isBlank(string)){
                return;
            }
            try {
                Nodes nodes = mapper.readValue(string, new TypeReference<Nodes>() {
                });
                result.add(nodes);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
        });
        return result;
    }




    // ========== 使用示例 ==========
    
    public static void main(String[] args) throws JsonProcessingException {
        // 示例1：从平面列表构建树
        // 构建组织树
        //        公司
        //       / | \
        //    财务 研发 人事
        //    / \    / \
        // 会计 出纳 招聘 培训
        //          / \
        //       校招 社招


        System.out.println("=== 从平面列表构建树 ===");
        List<Nodes> flatList = new ArrayList<>();

      /*  flatList.add(new Nodes("1", "", "公司","company", "组织"));
        flatList.add(new Nodes("2", "1", "财务部","finance", "部门"));
        flatList.add(new Nodes("3", "1", "研发部","rd", "部门"));
        flatList.add(new Nodes("4", "1", "人事部","hr", "部门"));
        flatList.add(new Nodes("5", "2", "会计组", "kj","小组"));
        flatList.add(new Nodes("6", "2", "出纳组","cn", "小组"));
        flatList.add(new Nodes("7", "4", "招聘组","zp", "小组"));
        flatList.add(new Nodes("8", "4", "培训组","px", "小组"));
        flatList.add(new Nodes("9", "7", "校招","xz", "团队"));
        flatList.add(new Nodes("10", "7", "社招","sz", "团队"));*/

        flatList.add(new Nodes("b98ed028-3fb6-47ce-85ad-b976baad4407", "", "组织测试下位666","ENTITY_org_test666", "organization"));
        flatList.add(new Nodes("40247010-f89b-43df-8d35-0662e82126a6", "b98ed028-3fb6-47ce-85ad-b976baad4407", "组织测试下位666_二级","ENTITY_org_test666_2", "organization"));
        flatList.add(new Nodes("5ef07ead-610e-4715-865d-0fef0acbe31b", "b98ed028-3fb6-47ce-85ad-b976baad4407", "实体测试888","ENTITY_stcs888", "organization"));


        Nodes company = buildTree(flatList, "");
        System.out.println("公司节点: " + JSONObject.toJSONString(company));

        List<Nodes> pathToRoot = getChildren(findFirstNode(company, node -> node.getCode().equals("ENTITY_org_test666")), true);
//        Map<String, Object> map = new HashMap<>();
//        BeanUtil.copyProperties(pathToRoot, map);
//        map.remove("children");
        JSONArray jsonArray = new JSONArray();
        pathToRoot.forEach(v -> {
            Map<String, Object> map = new HashMap<>();
            BeanUtil.copyProperties(v, map);
            map.remove("children");
            jsonArray.add(map);
        });
        System.out.println("组织测试下位666节点到根节点的路径: " + JSONObject.toJSONString(jsonArray));
/*
        List<Nodes> children = company.getChildren();
        System.out.println("公司节点的子节点: " + JSONObject.toJSONString(children));

//        List<Nodes> resultNodeList = getResultNodeList(JSONObject.toJSONString(children));
        List<Map<String, Object>> listMap =mapper.readValue(JSONObject.toJSONString(children),  new TypeReference<List<Map<String, Object>>>(){});
        List<Map<String, Object>> mapList = flattenNodes(listMap);


        System.out.println("resultNodeList: " + JSONObject.toJSONString(mapList));
        System.out.println("构建的树结构: " + depthFirstTraversal(company));
        Nodes cwb = findFirstNode(company, node -> node.getName().equals("财务部"));
        Nodes kj = findFirstNode(company, node -> node.getName().equals("会计组"));
        Nodes cn = findFirstNode(company, node -> node.getName().equals("出纳组"));
        Nodes zp = findFirstNode(company, node -> node.getName().equals("招聘组"));
        Nodes rs = findFirstNode(company, node -> node.getName().equals("人事部"));

        System.out.println("\n=== 测试基本查询 ===");
        // 测试基本查询
        List<Nodes> directChildren = getDirectChildren(rs);
        System.out.println("人事部的直接子节点的json: " + JSONObject.toJSONString(directChildren));
        System.out.println("财务部的直接子节点: " + getDirectChildren(cwb));
        System.out.println("人事部的直接子节点: " + getDirectChildren(rs));
        System.out.println("公司的所有子节点: " + getChildren(company, true));
        System.out.println("公司的子节点: " + getChildren(company, false));

        System.out.println("人事的所有子节点: " + getChildren(rs, true));
        System.out.println("人事的子节点: " + getChildren(rs, false));

        List<Nodes> children2 = getChildren(rs, true);
        Set<String> idSets=new HashSet<>();
        JSONArray jsonArray3 = new JSONArray();
        children2.forEach(v -> {
            Map<String, Object> map = new HashMap<>();
            BeanUtil.copyProperties(v, map);
            map.remove("children");
            jsonArray3.add(map);
            String id =(String) map.get("id");
            String parentId = (String) map.get("parentId");
            if(StrUtil.isNotBlank(id)){
                idSets.add(id);
            }
            if(StrUtil.isNotBlank(parentId)){
                idSets.add(parentId);
            }
        });
        System.out.println("idSets666:"+idSets);
        Set<String> idSets2=new HashSet<>();
        jsonArray3.forEach(v->{
            Map<String, String> jb=(Map<String, String>) v;
            String id = jb.get("id");
            String parentId = jb.get("parentId");
            if(StrUtil.isNotBlank(id)){
                idSets2.add(id);
            }
            if(StrUtil.isNotBlank(parentId)){
                idSets2.add(parentId);
            }
        });
        System.out.println("idSets:"+idSets2);


        System.out.println("人事的子节点8999"+JSONObject.toJSONString(jsonArray3));

        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(getDirectParent(kj, company)));
        List<Nodes> directChildren1 = getDirectChildren(rs);
        JSONArray jsonArray2 = new JSONArray();
        directChildren1.forEach(v -> {
            Map<String, Object> map = new HashMap<>();
            BeanUtil.copyProperties(v, map);
            map.remove("children");
            jsonArray2.add(map);
        });
        System.out.println("财务部的直接子节点99999999: " + JSONObject.toJSONString(jsonArray2));
        System.out.println("会计组的直接父节点: " + JSONObject.toJSONString(jsonObject.remove("children")));
        System.out.println("招聘组的直接父节点: " + getDirectParent(zp, company));
        Nodes directParent = getDirectParent(zp, company);
        Map<String,Object> map3=new HashMap<>();
        BeanUtil.copyProperties(directParent,map3);
        map3.remove("children");
        System.out.println("招聘组的直接父节点89: " + JSONObject.toJSONString(map3));

        List<Nodes> result=new ArrayList<>();
        List<Nodes> children1 = getChildren(company, true);
        children1.add(0,Nodes.builder().id(company.getId()).name(company.getName()).code(company.getCode()).parentId(company.getParentId()).type(company.getType()).build());
        result=getResultNodeList(children1);
        System.out.println("99999999: " + JSONObject.toJSONString(result));

        System.out.println("\n=== 测试扩展查询 ===");
        // 测试扩展查询
        List<Nodes> pathToRoot = getPathToRoot(zp, company);
        System.out.println("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&");
        pathToRoot.forEach(node ->System.out.println(node.toString()));

        System.out.println("&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&&");
        System.out.println("\n招聘组的祖先节点: " + getAncestors(zp, company));
        System.out.println("招聘组到公司的路径: " + getPathToRoot(zp, company));
        List<Nodes> zp1 = getCurrentNodeToRoot(findFirstNode(company, node -> node.getCode().equals("xz")), company);
        System.out.println("招聘组到公司的路径，当前节点在前，根节点在后: " + JSONObject.toJSONString(zp1));


        JSONArray jsonArray=new JSONArray();
        zp1.forEach(v->{
            Map<String,Object> map=new HashMap<>();
            BeanUtil.copyProperties(v,map);
            map.remove("children");
            jsonArray.add(map);
        });
        System.out.println("招聘组到公司的路径，当前节点在后，根节点在前6666666666666: " + JSONObject.toJSONString(jsonArray));


        System.out.println("招聘组的深度: " + getDepth(zp, company));
        System.out.println("树的高度: " + getTreeHeight(company));

        // 测试遍历方法
        System.out.println("\n深度优先遍历结果: " + depthFirstTraversal(company));
        System.out.println("广度优先遍历结果: " + breadthFirstTraversal(company));

        // 测试判断方法
        System.out.println("\n招聘组是否是叶子节点: " + isLeaf(zp));
        System.out.println("财务部是否是根节点: " + isRoot(cwb, company));
        System.out.println("会计组和招聘组是否在同一路径: " +
                isOnSamePath(kj, zp, company));
        System.out.println("会计组和财务部是否在同一路径: " +
                isOnSamePath(kj, company, company));

        // 测试操作类方法
        System.out.println("\n查找所有团队节点: " +
                findNodes(company, node -> node.getType().equals("小组")));
        System.out.println("树中节点总数: " + countNodes(company));
        System.out.println("查找第一个财务部相关节点: " +
                findFirstNode(company, node -> node.getName().contains("财务部")));*/
    }
}
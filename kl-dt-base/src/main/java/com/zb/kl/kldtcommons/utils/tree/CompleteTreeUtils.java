package com.zb.kl.kldtcommons.utils.tree;

import com.alibaba.fastjson.JSONObject;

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

        // 构建树结构
        for (T node : items) {
            if (rootId.equals(node.getId())) {
                continue; // 跳过根节点
            }
            
            T parent = nodeMap.get(node.getParentId());
            if (parent != null) {
                if (parent.getChildren() == null) {
                    parent.setChildren(new ArrayList<>());
                }
                parent.getChildren().add(node);
            }
        }

        return nodeMap.get(rootId);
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

    // ========== 示例实现 ==========
    
    public static class Department implements TreeNodes<Department> {
        private String id;
        private String parentId;
        private String name;

        private String code;
        private String type;
        private List<Department> children;

        public Department(String id, String parentId, String name, String code, String type) {
            this.id = id;
            this.parentId = parentId;
            this.name = name;
            this.code = code;
            this.type = type;
        }

        public Department(String id, String parentId, String name, String code, String type, List<Department> children) {
            this.id = id;
            this.parentId = parentId;
            this.name = name;
            this.code = code;
            this.type = type;
            this.children = children;
        }

        public void setId(String id) {
            this.id = id;
        }

        public void setParentId(String parentId) {
            this.parentId = parentId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        @Override
        public String getId() {
            return id;
        }

        @Override
        public String getParentId() {
            return parentId;
        }

        @Override
        public List<Department> getChildren() {
            return children;
        }

        @Override
        public void setChildren(List<Department> children) {
            this.children = children;
        }

        @Override
        public String toString() {
            return name + "(" + type + ")";
        }
    }

    // ========== 使用示例 ==========
    
    public static void main(String[] args) {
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
        List<Department> flatList = new ArrayList<>();

        flatList.add(new Department("1", null, "公司","company", "组织"));
        flatList.add(new Department("2", "1", "财务部","finance", "部门"));
        flatList.add(new Department("3", "1", "研发部","rd", "部门"));
        flatList.add(new Department("4", "1", "人事部","hr", "部门"));
        flatList.add(new Department("5", "2", "会计组", "kj","小组"));
        flatList.add(new Department("6", "2", "出纳组","cn", "小组"));
        flatList.add(new Department("7", "4", "招聘组","zp", "小组"));
        flatList.add(new Department("8", "4", "培训组","px", "小组"));
        flatList.add(new Department("9", "7", "校招","xz", "团队"));
        flatList.add(new Department("10", "7", "社招","sz", "团队"));

        Department company = buildTree(flatList, "1");
        System.out.println("公司节点: " + JSONObject.toJSONString(company));
        System.out.println("构建的树结构: " + depthFirstTraversal(company));
        Department cwb = findFirstNode(company, node -> node.name.equals("财务部"));
        Department kj = findFirstNode(company, node -> node.name.equals("会计组"));
        Department cn = findFirstNode(company, node -> node.name.equals("出纳组"));
        Department zp = findFirstNode(company, node -> node.name.equals("招聘组"));
        Department rs = findFirstNode(company, node -> node.name.equals("人事部"));

        System.out.println("\n=== 测试基本查询 ===");
        // 测试基本查询
        List<Department> directChildren = getDirectChildren(rs);
        System.out.println("人事部的直接子节点的json: " + JSONObject.toJSONString(directChildren));
        System.out.println("财务部的直接子节点: " + getDirectChildren(cwb));
        System.out.println("人事部的直接子节点: " + getDirectChildren(rs));
        System.out.println("公司的所有子节点: " + getChildren(company, true));
        System.out.println("公司的子节点: " + getChildren(company, false));
        System.out.println("会计组的直接父节点: " + getDirectParent(kj, company));
        System.out.println("招聘组的直接父节点: " + getDirectParent(zp, company));


        System.out.println("\n=== 测试扩展查询 ===");
        // 测试扩展查询
        System.out.println("\n招聘组的祖先节点: " + getAncestors(zp, company));
        System.out.println("招聘组到公司的路径: " + getPathToRoot(zp, company));
        System.out.println("招聘组到公司的路径，当前节点在前，根节点在后: " + getCurrentNodeToRoot(zp, company));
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
                findNodes(company, node -> node.type.equals("小组")));
        System.out.println("树中节点总数: " + countNodes(company));
        System.out.println("查找第一个财务部相关节点: " +
                findFirstNode(company, node -> node.name.contains("财务部")));
    }
}
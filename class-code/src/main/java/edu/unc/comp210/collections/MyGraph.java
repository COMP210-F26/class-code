package edu.unc.comp210.collections;

// An undirected graph stored as an adjacency list: each vertex maps to the list
// of its neighbors. Built entirely from our own collections.
public class MyGraph<V> {
    private MyHashMap<V, MyLinkedList<V>> adjacencyList; // vertex -> its neighbors
    private MyLinkedList<V> vertices;                     // MyHashMap has no keySet, so we track them here

    public MyGraph() {
        this.adjacencyList = new MyHashMap<>();
        this.vertices = new MyLinkedList<>();
    }

    public int size() {
        return vertices.size();
    }

    public boolean addVertex(V vertex) {
        if (adjacencyList.containsKey(vertex)) {
            return false; // already in the graph
        }
        adjacencyList.put(vertex, new MyLinkedList<>());
        vertices.add(vertex);
        return true;
    }

    public void addEdge(V u, V v) {
        addVertex(u);
        addVertex(v);
        adjacencyList.get(u).add(v);
        adjacencyList.get(v).add(u); // undirected: both ways
    }

    public boolean hasEdge(V u, V v) {
        return adjacencyList.containsKey(u) && adjacencyList.get(u).contains(v);
    }

    public MyLinkedList<V> neighbors(V vertex) {
        return adjacencyList.get(vertex);
    }

    // Returns every vertex reachable from start, in the order BFS reaches them:
    // start first, then its neighbors (ring 1), then theirs (ring 2), and so on.
    public MyList<V> breadthFirstSearch(V start) {
        MyList<V> order = new MyArrayList<>();
        if(!adjacencyList.containsKey(start)){
            return order;
        }


        MyQueue<V> queue = new MyArrayDeque<>();
        MySet<V> visited = new MyHashSet<>();

        queue.offer(start);
        visited.add(start);


        while(queue.size() > 0){
            V cur = queue.poll();
            order.add(cur);
            for(V v: adjacencyList.get(cur)){
                if(!visited.contains(v)){
                    visited.add(v);
                    queue.offer(v);
                }
            }
        }

        return order; // queue is empty, and visited is exactly the reachable vertices
    }

    // Returns every vertex reachable from start, in the order DFS reaches them:
    // follow one path as deep as it goes, then backtrack and try the next.
    public MyList<V> depthFirstSearch(V start) {
        MyList<V> order = new MyArrayList<>();
        if (!adjacencyList.containsKey(start)) {
            return order; // start is not in the graph, so nothing is reachable
        }

        MyStack<V> stack = new MyArrayDeque<>(); // the frontier
        MySet<V> visited = new MyHashSet<>();

        stack.push(start);
        while (stack.size() > 0) {
            V u = stack.pop();
            if (visited.contains(u)) {
                continue; // pushed twice before we got to it; skip the extra copy
            }
            visited.add(u); // mark when it comes off the stack, so the deepest vertex wins
            order.add(u);
            for (V v : adjacencyList.get(u)) {
                if (!visited.contains(v)) {
                    stack.push(v);
                }
            }
        }
        return order; // stack is empty: visited is exactly the reachable vertices
    }

    @Override
    public String toString() {
        String result = "";
        for (V vertex : vertices) {
            result += vertex + " -> " + adjacencyList.get(vertex) + "\n";
        }
        return result;
    }

    public static void main(String[] args) {
        // The habitat graph from lecture: an edge means two animals share a habitat.
        MyGraph<String> habitats = new MyGraph<>();
        habitats.addEdge("Doobi", "Kali");
        habitats.addEdge("Doobi", "Ziggy");
        habitats.addEdge("Kali", "Ziggy");
        habitats.addEdge("Ziggy", "Waddy");
        habitats.addEdge("Waddy", "Mimi");

        System.out.print(habitats);
        System.out.println("BFS from Doobi: " + habitats.breadthFirstSearch("Doobi"));
        System.out.println("DFS from Doobi: " + habitats.depthFirstSearch("Doobi"));
        System.out.println("BFS from Mimi:  " + habitats.breadthFirstSearch("Mimi"));
        System.out.println("DFS from Mimi:  " + habitats.depthFirstSearch("Mimi"));

        habitats.addVertex("Lonely"); // shares a habitat with no one
        System.out.println("BFS from Lonely: " + habitats.breadthFirstSearch("Lonely"));
        System.out.println("DFS from Lonely: " + habitats.depthFirstSearch("Lonely"));
    }
}

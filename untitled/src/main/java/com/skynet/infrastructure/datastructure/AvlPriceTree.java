package com.skynet.infrastructure.datastructure;

import com.skynet.domain.Flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AvlPriceTree {

    private Node root;
    private int totalFlights;

    public void add(double price, Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        if (price < 0) throw new IllegalArgumentException("price must be >= 0");
        root = insert(root, price, flight);
        totalFlights++;
    }

    public List<Flight> findInRange(double minPrice, double maxPrice) {
        List<Flight> result = new ArrayList<>();
        if (minPrice > maxPrice) return result;
        collectRange(root, minPrice, maxPrice, result);
        return result;
    }

    public void remove(double price, Flight flight) {
        Objects.requireNonNull(flight, "flight must not be null");
        Removal removal = new Removal();
        root = remove(root, price, flight, removal);
        if (removal.removed) totalFlights--;
    }

    public int size() {
        return totalFlights;
    }

    private Node insert(Node node, double price, Flight flight) {
        if (node == null) return new Node(price, flight);
        int cmp = Double.compare(price, node.price);
        if (cmp < 0) node.left = insert(node.left, price, flight);
        else if (cmp > 0) node.right = insert(node.right, price, flight);
        else {
            node.flights.add(flight);
            return node;
        }
        return rebalance(node);
    }

    private Node remove(Node node, double price, Flight flight, Removal removal) {
        if (node == null) return null;

        int cmp = Double.compare(price, node.price);
        if (cmp < 0) node.left = remove(node.left, price, flight, removal);
        else if (cmp > 0) node.right = remove(node.right, price, flight, removal);
        else {
            if (!node.flights.remove(flight)) return node;
            removal.removed = true;
            if (!node.flights.isEmpty()) return node;
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            Node successor = min(node.right);
            node.price = successor.price;
            node.flights = new ArrayList<>(successor.flights);
            node.right = removeWholePrice(node.right, successor.price);
        }
        return rebalance(node);
    }

    private Node removeWholePrice(Node node, double price) {
        if (node == null) return null;
        int cmp = Double.compare(price, node.price);
        if (cmp < 0) node.left = removeWholePrice(node.left, price);
        else if (cmp > 0) node.right = removeWholePrice(node.right, price);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node successor = min(node.right);
            node.price = successor.price;
            node.flights = new ArrayList<>(successor.flights);
            node.right = removeWholePrice(node.right, successor.price);
        }
        return rebalance(node);
    }

    private void collectRange(Node node, double minPrice, double maxPrice, List<Flight> result) {
        if (node == null) return;
        if (Double.compare(minPrice, node.price) < 0) collectRange(node.left, minPrice, maxPrice, result);
        if (Double.compare(minPrice, node.price) <= 0 && Double.compare(node.price, maxPrice) <= 0) {
            result.addAll(node.flights);
        }
        if (Double.compare(node.price, maxPrice) < 0) collectRange(node.right, minPrice, maxPrice, result);
    }

    private Node min(Node node) {
        Node current = node;
        while (current.left != null) current = current.left;
        return current;
    }

    private Node rebalance(Node node) {
        updateHeight(node);
        int balance = height(node.left) - height(node.right);
        if (balance > 1) {
            if (height(node.left.left) < height(node.left.right)) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (balance < -1) {
            if (height(node.right.right) < height(node.right.left)) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private Node rotateRight(Node node) {
        Node newRoot = node.left;
        Node moved = newRoot.right;
        newRoot.right = node;
        node.left = moved;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }

    private Node rotateLeft(Node node) {
        Node newRoot = node.right;
        Node moved = newRoot.left;
        newRoot.left = node;
        node.right = moved;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(Node node) {
        node.height = Math.max(height(node.left), height(node.right)) + 1;
    }

    private static final class Node {
        private double price;
        private List<Flight> flights = new ArrayList<>();
        private Node left;
        private Node right;
        private int height = 1;

        private Node(double price, Flight flight) {
            this.price = price;
            this.flights.add(flight);
        }
    }

    private static final class Removal {
        private boolean removed;
    }
}

#pragma once

#include <cstddef>
#include <ios>
#include <iterator>
#include <random>
#include <type_traits>

namespace ct {

template <typename T, std::uniform_random_bit_generator RandGen = std::mt19937>
class Treap {
  static_assert(!std::is_const_v<T>, "T must be non-const");
  static_assert(std::is_copy_constructible_v<T>, "T must have a copy constructor");
  static_assert(std::is_nothrow_move_constructible_v<T>, "T must have a non-throwing move constructor");
  static_assert(
      std::is_nothrow_copy_constructible_v<RandGen>,
      "Random Generator must have a non-throwing copy constructor"
  );
  static_assert(
      std::is_nothrow_move_constructible_v<RandGen>,
      "Random Generator must have a non-throwing move constructor"
  );
  static_assert(std::is_nothrow_swappable_v<RandGen>, "Random Generator must have a non-throwing swap");

private:
  using priority_type = decltype(std::declval<RandGen>()());

  struct BaseNode {
    BaseNode* left = nullptr;
    BaseNode* parent = nullptr;
    BaseNode* right = nullptr;

    void swap(BaseNode& other) {
      std::swap(left, other.left);
      std::swap(parent, other.parent);
      std::swap(right, other.right);
    }

    bool is_sentinel() {
      return parent == nullptr;
    }
  };

  struct Node : BaseNode {
    T value;
    priority_type priority;

    template <typename U>
    Node(U&& value, priority_type priority)
        : value(std::forward<U>(value))
        , priority(priority) {}

    Node* get_left() const {
      return static_cast<Node*>(this->left);
    }

    Node* get_right() const {
      return static_cast<Node*>(this->right);
    }

    Node* get_parent() const {
      return static_cast<Node*>(this->parent);
    }

    void upd_left_son(Node* left_son) {
      this->left = left_son;
      if (left_son != nullptr) {
        left_son->parent = this;
      }
    }

    void upd_right_son(Node* right_son) {
      this->right = right_son;
      if (right_son != nullptr) {
        right_son->parent = this;
      }
    }
  };

  class BasicIterator {
  public:
    using value_type = T;
    using reference = const T&;
    using pointer = const T*;
    using difference_type = std::ptrdiff_t;
    using iterator_category = std::bidirectional_iterator_tag;

    BasicIterator() = default;
    ~BasicIterator() = default;
    BasicIterator(const BasicIterator&) = default;
    BasicIterator& operator=(const BasicIterator&) = default;

    reference operator*() const {
      return static_cast<Node*>(_node)->value;
    }

    pointer operator->() const {
      return &static_cast<Node*>(_node)->value;
    }

    BasicIterator& operator++() {
      if (_node == nullptr) {
        return *this;
      }
      if (_node->right != nullptr) {
        _node = find_min(_node->right);
      } else {
        BaseNode* parent = _node->parent;
        while (parent != nullptr && parent->right == _node) {
          _node = parent;
          parent = _node->parent;
        }
        _node = parent;
      }
      return *this;
    }

    BasicIterator operator++(int) {
      BasicIterator tmp = *this;
      ++*this;
      return tmp;
    }

    BasicIterator& operator--() {
      if (_node == nullptr) {
        return *this;
      }
      if (_node->left != nullptr) {
        _node = find_max(_node->left);
      } else {
        BaseNode* parent = _node->parent;
        while (parent != nullptr && parent->left == _node) {
          _node = parent;
          parent = _node->parent;
        }
        _node = parent;
      }
      return *this;
    }

    BasicIterator operator--(int) {
      BasicIterator tmp = *this;
      --*this;
      return tmp;
    }

    friend bool operator==(const BasicIterator& lhs, const BasicIterator& rhs) {
      return lhs._node == rhs._node;
    }

    friend bool operator!=(const BasicIterator& lhs, const BasicIterator& rhs) {
      return !(lhs == rhs);
    }

    friend bool operator<(const BasicIterator& lhs, const BasicIterator& rhs) {
      if (lhs._node->is_sentinel()) {
        return false;
      }
      if (rhs._node->is_sentinel()) {
        return true;
      }
      return static_cast<Node*>(lhs._node)->value < static_cast<Node*>(rhs._node)->value;
    }

    friend bool operator>(const BasicIterator& lhs, const BasicIterator& rhs) {
      return rhs < lhs;
    }

    friend bool operator<=(const BasicIterator& lhs, const BasicIterator& rhs) {
      return !(rhs < lhs);
    }

    friend bool operator>=(const BasicIterator& lhs, const BasicIterator& rhs) {
      return !(lhs < rhs);
    }

  private:
    BasicIterator get_next() {
      BasicIterator tmp = *this;
      ++tmp;
      return tmp;
    }

    explicit BasicIterator(BaseNode* node)
        : _node(node) {}

    static BaseNode* find_min(BaseNode* node) {
      if (node == nullptr) {
        return nullptr;
      }
      if (node->left != nullptr) {
        return find_min(node->left);
      } else {
        return node;
      }
    }

    static BaseNode* find_max(BaseNode* node) {
      if (node == nullptr) {
        return nullptr;
      }
      if (node->right != nullptr) {
        return find_max(node->right);
      } else {
        return node;
      }
    }

    BaseNode* _node;
    friend class Treap;
  };

public:
  using ValueType = T;

  using Reference = T&;
  using ConstReference = const T&;

  using Pointer = void*;
  using ConstPointer = void*;

  using Iterator = BasicIterator;
  using ConstIterator = BasicIterator;

  using ReverseIterator = std::reverse_iterator<Iterator>;
  using ConstReverseIterator = std::reverse_iterator<ConstIterator>;

  Treap() noexcept
      : _randGen()
      , _root()
      , _size(0) {}

  explicit Treap(const RandGen& rg) noexcept
      : _randGen(rg)
      , _root()
      , _size(0) {}

  Treap(const Treap& other)
      : Treap() {
    Node* tree = build_tree(other.get_real_root());
    _root.left = tree;
    if (tree != nullptr) {
      tree->parent = &_root;
    }
    _size = other.size();
  }

  Treap(Treap&& other) noexcept
      : Treap() {
    swap(*this, other);
  }

  Treap& operator=(const Treap& other) {
    if (this != &other) {
      Treap tmp(other);
      swap(*this, tmp);
    }
    return *this;
  }

  Treap& operator=(Treap&& other) noexcept {
    if (this != &other) {
      Treap tmp(std::move(other));
      swap(*this, tmp);
    }
    return *this;
  }

  ~Treap() {
    clear();
  }

  void clear() noexcept {
    destroy_tree(get_real_root());
    _root.left = nullptr;
    _size = 0;
  }

  std::size_t size() const noexcept {
    return _size;
  }

  bool empty() const noexcept {
    return _size == 0;
  }

  ConstIterator begin() const noexcept {
    return ConstIterator(ConstIterator::find_min(const_cast<BaseNode*>(&_root)));
  }

  ConstIterator end() const noexcept {
    return ConstIterator(const_cast<BaseNode*>(&_root));
  }

  ConstReverseIterator rbegin() const noexcept {
    return std::make_reverse_iterator(end());
  }

  ConstReverseIterator rend() const noexcept {
    return std::make_reverse_iterator(begin());
  }

  std::pair<Iterator, bool> insert(const T& value) {
    return insert_impl(value);
  }

  std::pair<Iterator, bool> insert(T&& value) {
    return insert_impl(std::move(value));
  }

  Iterator erase(ConstIterator pos) noexcept {
    Iterator res = pos.get_next();
    Node* node = static_cast<Node*>(pos._node);
    Node* l = node->get_left();
    Node* r = node->get_right();
    node->left = nullptr;
    node->right = nullptr;
    if (l != nullptr) {
      l->parent = nullptr;
    }
    if (r != nullptr) {
      r->parent = nullptr;
    }
    Node* new_node = merge(l, r);
    BaseNode* parent = node->parent;
    if (parent->left == node) {
      parent->left = new_node;
      if (new_node != nullptr) {
        new_node->parent = parent;
      }
    } else {
      parent->right = new_node;
      if (new_node != nullptr) {
        new_node->parent = parent;
      }
    }
    node->parent = nullptr;
    delete node;
    --_size;
    return res;
  }

  std::size_t erase(const T& value) {
    ConstIterator it = find(value);
    if (it == end()) {
      return 0;
    }
    erase(it);
    return 1;
  }

  ConstIterator lower_bound(const T& value) const {
    Node* res = lower_bound_impl(get_real_root(), value);
    return res == nullptr ? end() : ConstIterator(res);
  }

  ConstIterator upper_bound(const T& value) const {
    ConstIterator it = lower_bound(value);
    if (it != end() && *it == value) {
      ++it;
    }
    return it;
  }

  ConstIterator find(const T& value) const {
    ConstIterator it = lower_bound(value);
    if (it != end() && *it == value) {
      return it;
    } else {
      return end();
    }
  }

  friend void swap(Treap& lhs, Treap& rhs) noexcept {
    if (&lhs != &rhs) {
      swap(lhs._randGen, rhs._randGen);

      if (lhs._root.left != nullptr) {
        lhs._root.left->parent = &rhs._root;
      }
      if (rhs._root.left != nullptr) {
        rhs._root.left->parent = &lhs._root;
      }
      lhs._root.swap(rhs._root);
      std::swap(lhs._size, rhs._size);
    }
  }

private:
  Node* get_real_root() const {
    return static_cast<Node*>(_root.left);
  }

  Node* lower_bound_impl(Node* node, const T& value) const {
    if (node == nullptr) {
      return nullptr;
    }
    if (node->value >= value) {
      Node* res = lower_bound_impl(node->get_left(), value);
      if (res != nullptr) {
        return res;
      } else {
        return node;
      }
    } else {
      return lower_bound_impl(node->get_right(), value);
    }
  }

  Node* build_tree(Node* src) {
    if (src == nullptr) {
      return nullptr;
    }
    Node* l = build_tree(src->get_left());
    Node* r = nullptr;
    try {
      r = build_tree(src->get_right());
    } catch (...) {
      destroy_tree(l);
      throw;
    }
    Node* new_node = nullptr;
    try {
      new_node = new Node(src->value, src->priority);
    } catch (...) {
      destroy_tree(l);
      destroy_tree(r);
      throw;
    }
    new_node->upd_left_son(l);
    new_node->upd_right_son(r);
    return new_node;
  }

  void destroy_tree(Node* node) {
    if (node == nullptr) {
      return;
    }
    destroy_tree(node->get_left());
    destroy_tree(node->get_right());
    delete node;
  }

  template <typename U>
  std::pair<Iterator, bool> insert_impl(U&& value) {
    Iterator it = find(value);
    if (it != end()) {
      return {it, false};
    }
    std::pair<Node*, Node*> split_res = split(get_real_root(), value);
    Node* new_node = nullptr;
    try {
      new_node = new Node(std::forward<U>(value), _randGen());
    } catch (...) {
      Node* res1 = merge(split_res.first, split_res.second);
      _root.left = res1;
      if (res1 != nullptr) {
        res1->parent = &_root;
      }
      throw;
    }
    Node* res = merge(split_res.first, merge(new_node, split_res.second));
    _root.left = res;
    res->parent = &_root;
    ++_size;
    return {Iterator(new_node), true};
  }

  Node* merge(Node* l, Node* r) {
    if (l == nullptr) {
      return r;
    }
    if (r == nullptr) {
      return l;
    }
    if (l->priority > r->priority) {
      Node* res = merge(l->get_right(), r);
      l->upd_right_son(res);
      return l;
    } else {
      Node* res = merge(l, r->get_left());
      r->upd_left_son(res);
      return r;
    }
  }

  std::pair<Node*, Node*> split(Node* node, const T& value) {
    if (node == nullptr) {
      return {nullptr, nullptr};
    }
    if (node->value > value) { // can throw
      std::pair<Node*, Node*> tmp = split(node->get_left(), value);
      node->upd_left_son(tmp.second);
      if (tmp.first) {
        tmp.first->parent = nullptr;
      }
      return {tmp.first, node};
    } else {
      std::pair<Node*, Node*> tmp = split(node->get_right(), value);
      node->upd_right_son(tmp.first);
      if (tmp.second) {
        tmp.second->parent = nullptr;
      }
      return {node, tmp.second};
    }
  }

  RandGen _randGen;
  BaseNode _root;
  size_t _size;
};

} // namespace ct

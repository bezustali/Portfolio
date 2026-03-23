#pragma once

#include <algorithm>
#include <cstddef>
#include <memory>
#include <type_traits>

namespace ct {

template <typename T, size_t SMALL_SIZE>
class SocowVector {
  static_assert(std::is_copy_constructible_v<T>, "T must have a copy constructor");
  static_assert(std::is_nothrow_move_constructible_v<T>, "T must have a non-throwing move constructor");
  static_assert(std::is_copy_assignable_v<T>, "T must have a copy assignment operator");
  static_assert(std::is_nothrow_move_assignable_v<T>, "T must have a non-throwing move assignment operator");
  static_assert(std::is_nothrow_swappable_v<T>, "T must have a non-throwing swap");

  static_assert(SMALL_SIZE > 0, "SMALL_SIZE must be positive");

public:
  using ValueType = T;

  using Reference = T&;
  using ConstReference = const T&;

  using Pointer = T*;
  using ConstPointer = const T*;

  using Iterator = Pointer;
  using ConstIterator = ConstPointer;

  // Constructors

  SocowVector() noexcept
      : _size(0)
      , _capacity(SMALL_SIZE) {}

  SocowVector(const SocowVector& other)
      : _size(other._size)
      , _capacity(other._capacity) {
    if (other.small()) {
      std::uninitialized_copy(other.begin(), other.end(), _small_data);
    } else {
      _big_data = other._big_data;
      add_ref();
    }
  }

  SocowVector(SocowVector&& other) noexcept
      : SocowVector() {
    swap(other);
  }

  SocowVector& operator=(const SocowVector& other) {
    if (this != &other) {
      SocowVector tmp(other);
      *this = std::move(tmp);
    }
    return *this;
  }

  SocowVector& operator=(SocowVector&& other) noexcept {
    if (this != &other) {
      destroy();
      if (other.small()) {
        std::uninitialized_move(other.begin(), other.end(), _small_data);
      } else {
        _big_data = other._big_data;
        add_ref();
      }
      _size = other._size;
      _capacity = other._capacity;
      other.clear();
    }
    return *this;
  }

  ~SocowVector() noexcept {
    destroy();
  }

  // Size

  size_t size() const noexcept {
    return _size;
  }

  size_t capacity() const noexcept {
    return _capacity;
  }

  bool empty() const noexcept {
    return size() == 0;
  }

  // Elemenct access

  Reference operator[](size_t index) {
    return *(data() + index);
  }

  ConstReference operator[](size_t index) const noexcept {
    return *(data() + index);
  }

  Reference front() {
    return (*this)[0];
  }

  ConstReference front() const noexcept {
    return (*this)[0];
  }

  Reference back() {
    return (*this)[size() - 1];
  }

  ConstReference back() const noexcept {
    return (*this)[size() - 1];
  }

  // Modify operations

  void push_back(const T& value) {
    push_back_impl(value);
  }

  void push_back(T&& value) {
    push_back_impl(std::move(value));
  }

  void pop_back() {
    erase(cbegin() + size() - 1, cend());
  }

  Iterator insert(ConstIterator pos, const T& value) {
    return insert_impl(pos, value);
  }

  Iterator insert(ConstIterator pos, T&& value) {
    return insert_impl(pos, std::move(value));
  }

  Iterator erase(ConstIterator pos) {
    return erase(pos, pos + 1);
  }

  Iterator erase(ConstIterator first, ConstIterator last) {
    size_t offset = first - cbegin();
    std::ptrdiff_t cnt = last - first;
    if (small() || (!small() && _big_data->_ref_count == 1)) {
      std::rotate(begin() + offset, begin() + (last - begin()), end());
      std::destroy_n(std::make_reverse_iterator(end()), cnt);
      _size -= cnt;
    } else if (cnt != 0) {
      SocowVector tmp;
      tmp.reserve(size() - cnt);
      for (size_t i = 0; i < offset; ++i) {
        tmp.push_back(*(cbegin() + i));
      }
      for (size_t i = offset + cnt; i < size(); ++i) {
        tmp.push_back(*(cbegin() + i));
      }
      swap(tmp);
    }
    return cbegin() + offset;
  }

  // Iterators

  Pointer data() {
    if (small()) {
      return _small_data;
    } else {
      unshare(capacity());
      return _big_data->_data;
    }
  }

  ConstPointer data() const noexcept {
    return small() ? _small_data : _big_data->_data;
  }

  Iterator begin() {
    return data();
  }

  ConstIterator begin() const noexcept {
    return data();
  }

  Iterator end() {
    return begin() + size();
  }

  ConstIterator end() const noexcept {
    return begin() + size();
  }

  void swap(SocowVector& other) noexcept {
    if (this == &other) {
      return;
    }
    if (small() && other.small() && other.size() >= size()) {
      std::swap_ranges(begin(), end(), other.begin());
      std::uninitialized_move(other.begin() + size(), other.end(), end());
      clear_data(other.begin(), size(), other.size());
    } else if (!small() && !other.small()) {
      std::swap(_big_data, other._big_data);
    } else if (small() && !other.small()) {
      DynamicData* tmp = other._big_data;
      other._big_data = nullptr;
      std::uninitialized_move(begin(), end(), other._small_data);
      clear_data();
      _big_data = tmp;
    } else {
      other.swap(*this);
      return;
    }
    std::swap(_size, other._size);
    std::swap(_capacity, other._capacity);
  }

  void clear() {
    if (small()) {
      clear_data();
    } else {
      if (_big_data->_ref_count == 1) {
        clear_data();
      } else {
        remove_ref();
        _big_data = nullptr;
        _capacity = SMALL_SIZE;
      }
    }
    _size = 0;
  }

  void reserve(size_t new_capacity) {
    if (size() >= new_capacity) {
      return;
    }
    if (small() && new_capacity > capacity()) {
      DynamicData* tmp = new_dynamic_data(new_capacity);
      small_to_big(tmp, new_capacity);
    } else if (!small() && _big_data->_ref_count > 1) {
      if (new_capacity > SMALL_SIZE) {
        unshare(new_capacity);
      } else {
        shrink_to_fit();
      }
    } else if (!small() && _big_data->_ref_count == 1 && new_capacity > capacity()) {
      unshare(new_capacity);
    }
  }

  void shrink_to_fit() {
    if (small()) {
      return;
    }
    if (size() > SMALL_SIZE) {
      unshare(size());
    } else {
      DynamicData* tmp = _big_data;
      _big_data = nullptr;
      if (tmp->_ref_count == 1) {
        std::uninitialized_move(tmp->_data, tmp->_data + size(), _small_data);
      } else {
        try {
          std::uninitialized_copy(tmp->_data, tmp->_data + size(), _small_data);
        } catch (...) {
          _big_data = tmp;
          throw;
        }
      }
      remove_ref(tmp);
      _capacity = SMALL_SIZE;
    }
  }

private:
  struct DynamicData {
    size_t _ref_count;
    T _data[0];
  };

  constexpr size_t get_align() {
    return std::max(alignof(size_t), alignof(T));
  }

  Iterator cbegin() {
    if (small()) {
      return _small_data;
    } else {
      return _big_data->_data;
    }
  }

  Iterator cend() {
    return cbegin() + size();
  }

  template <typename U>
  Iterator insert_impl(ConstIterator pos, U&& value) {
    size_t offset = pos - cbegin();
    push_back(std::forward<U>(value));
    std::rotate(begin() + offset, end() - 1, end());
    return begin() + offset;
  }

  template <typename U>
  void push_back_impl(U&& value) {
    if (size() == capacity()) {
      size_t new_capacity = capacity() * 2;
      if (small()) {
        DynamicData* tmp = big_data_with_add(std::forward<U>(value), new_capacity);
        small_to_big(tmp, new_capacity);
      } else {
        push_back_to_big_data(std::forward<U>(value), new_capacity);
      }
      _capacity = new_capacity;
    } else {
      if (small() || _big_data->_ref_count == 1) {
        new (data() + size()) T(std::forward<U>(value));
      } else {
        push_back_to_big_data(std::forward<U>(value), capacity());
      }
    }
    ++_size;
  }

  template <typename U>
  void push_back_to_big_data(U&& value, size_t new_capacity) {
    DynamicData* tmp = big_data_with_add(std::forward<U>(value), new_capacity);
    try {
      to_other_big_data(tmp);
    } catch (...) {
      (tmp->_data + size())->~T();
      ::operator delete(tmp, std::align_val_t(get_align()));
      throw;
    }
    remove_ref();
    _big_data = tmp;
  }

  template <typename U>
  DynamicData* big_data_with_add(U&& value, size_t new_capacity) {
    DynamicData* tmp = new_dynamic_data(new_capacity);
    try {
      new (tmp->_data + size()) T(std::forward<U>(value));
    } catch (...) {
      ::operator delete(tmp, std::align_val_t(get_align()));
      throw;
    }
    return tmp;
  }

  // COW methods

  void unshare(size_t new_capacity) {
    if (new_capacity == capacity() && _big_data->_ref_count == 1) {
      return;
    }
    DynamicData* new_big_data = new_dynamic_data(new_capacity);
    try {
      to_other_big_data(new_big_data);
    } catch (...) {
      ::operator delete(new_big_data, std::align_val_t(get_align()));
      throw;
    }
    _capacity = new_capacity;
    remove_ref();
    _big_data = new_big_data;
  }

  void to_other_big_data(DynamicData* other) {
    if (_big_data->_ref_count == 1) {
      std::uninitialized_move(begin(), end(), other->_data);
    } else {
      std::uninitialized_copy(cbegin(), cend(), other->_data);
    }
  }

  void add_ref() {
    ++_big_data->_ref_count;
  }

  void remove_ref() {
    remove_ref(_big_data);
  }

  void remove_ref(DynamicData* ptr) {
    if (--ptr->_ref_count == 0) {
      clear_data(ptr->_data, 0, size());
      ::operator delete(ptr, std::align_val_t(get_align()));
    }
  }

  // SO methods

  bool small() const {
    return capacity() == SMALL_SIZE;
  }

  void small_to_big(DynamicData* new_big_data, size_t new_capacity) {
    std::uninitialized_move(begin(), end(), new_big_data->_data);
    clear_data();
    _capacity = new_capacity;
    _big_data = new_big_data;
  }

  DynamicData* new_dynamic_data(size_t new_capacity) {
    DynamicData* new_data = static_cast<DynamicData*>(
        ::operator new(sizeof(DynamicData) + sizeof(T) * new_capacity, std::align_val_t(get_align()))
    );
    new_data->_ref_count = 1;
    return new_data;
  }

  void destroy() {
    if (small()) {
      clear();
    } else {
      remove_ref();
    }
  }

  void clear_data() {
    Pointer ptr;
    if (small()) {
      ptr = _small_data;
    } else {
      ptr = _big_data->_data;
    }
    clear_data(ptr, 0, size());
  }

  void clear_data(Pointer ptr, size_t l, size_t r) {
    std::destroy_n(std::make_reverse_iterator(ptr + r), r - l);
  }

  size_t _size;
  size_t _capacity;

  union {
    T _small_data[SMALL_SIZE];
    DynamicData* _big_data;
  };
};

} // namespace ct

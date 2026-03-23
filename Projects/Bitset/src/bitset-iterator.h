#pragma once

#include "bitset-reference.h"
#include "word.h"

#include <iterator>

namespace ct {

template <typename T>
class BasicIterator {
public:
  using value_type = bool;
  using reference = BasicReference<T>;
  using pointer = void;
  using difference_type = std::ptrdiff_t;

  using iterator_category = std::random_access_iterator_tag;

  BasicIterator() = default;
  ~BasicIterator() = default;
  BasicIterator(const BasicIterator&) = default;
  BasicIterator& operator=(const BasicIterator&) = default;

  operator BasicIterator<const T>() const {
    return BasicIterator<const T>(_data, _offset);
  }

  BasicIterator(T* data, difference_type offset)
      : _data(data)
      , _offset(offset) {}

  reference operator*() const {
    return reference(_data[_offset / WORD_SIZE], _offset % WORD_SIZE);
  }

  BasicIterator& operator++() {
    ++_offset;
    return *this;
  }

  BasicIterator operator++(int) {
    BasicIterator tmp = *this;
    ++*this;
    return tmp;
  }

  BasicIterator& operator--() {
    --_offset;
    return *this;
  }

  BasicIterator operator--(int) {
    BasicIterator tmp = *this;
    --*this;
    return tmp;
  }

  friend bool operator==(const BasicIterator& lhs, const BasicIterator& rhs) {
    return lhs._offset == rhs._offset;
  }

  friend bool operator!=(const BasicIterator& lhs, const BasicIterator& rhs) {
    return !(lhs == rhs);
  }

  friend bool operator<(const BasicIterator& lhs, const BasicIterator& rhs) {
    return lhs._offset < rhs._offset;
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

  BasicIterator& operator+=(difference_type n) {
    _offset += n;
    return *this;
  }

  BasicIterator& operator-=(difference_type n) {
    return *this += -n;
  }

  BasicIterator operator+(difference_type n) const {
    BasicIterator result = *this;
    result += n;
    return result;
  }

  friend BasicIterator operator+(difference_type n, const BasicIterator& it) {
    BasicIterator result = it;
    return result + n;
  }

  BasicIterator operator-(difference_type n) const {
    return *this + (-n);
  }

  friend difference_type operator-(const BasicIterator& lhs, const BasicIterator& rhs) {
    return static_cast<difference_type>(lhs._offset) - static_cast<difference_type>(rhs._offset);
  }

  reference operator[](difference_type n) const {
    return *(*this + n);
  }

private:
  T* _data; // указывает на битсет
  std::size_t _offset; // смещение внутри битсета
};

} // namespace ct

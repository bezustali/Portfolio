#pragma once

#include "bitset-iterator.h"
#include "bitset-reference.h"
#include "word.h"

#include <algorithm>
#include <bit>
#include <ranges>
#include <string>

namespace ct {

template <typename T>
class BasicView {
public:
  using Value = bool;
  using Reference = BasicReference<T>;
  using ConstReference = BasicReference<const T>;
  using Iterator = BasicIterator<T>;
  using ConstIterator = BasicIterator<const T>;
  using View = BasicView<T>;
  using ConstView = BasicView<const T>;
  static constexpr std::size_t INIT = 0;
  static constexpr std::size_t NPOS = -1;

  BasicView(Iterator begin, Iterator end)
      : _begin(begin)
      , _end(end) {}

  operator BasicView<const T>() const {
    return BasicView<const T>(_begin, _end);
  }

  BasicView(const BasicView& rhs) = default;
  BasicView& operator=(const BasicView& rhs) = default;

  Iterator begin() const {
    return _begin;
  }

  Iterator end() const {
    return _end;
  }

  std::size_t size() const {
    return end() - begin();
  }

  bool empty() const {
    return size() == 0;
  }

  Reference operator[](std::size_t index) const {
    return _begin[index];
  }

  void swap(BasicView& rhs) {
    std::swap(_begin, rhs._begin);
    std::swap(_end, rhs._end);
  }

  friend void swap(BasicView& lhs, BasicView& rhs) {
    lhs.swap(rhs);
  }

  // Subview

  BasicView subview(std::size_t offset = 0, std::size_t count = NPOS) const {
    if (offset > size()) {
      return BasicView(end(), end());
    } else if (count <= size() - offset && count != NPOS) {
      return BasicView(begin() + offset, begin() + offset + count);
    } else {
      return BasicView(begin() + offset, end());
    }
  }

  const BasicView& flip() const& {
    operations_inner(INIT, NPOS, [](std::size_t init, Iterator& cur_point, std::size_t size) {
      word curWord = (*cur_point).getSubWord(size);
      curWord ^= utility::mask_n_ones(size);
      (*cur_point).setSubWord(curWord, size);
      return init;
    });
    return *this;
  }

  const BasicView& set() const& {
    operations_inner(INIT, NPOS, [](std::size_t init, Iterator& cur_point, std::size_t size) {
      (*cur_point).setSubWord(utility::mask_n_ones(size), size);
      return init;
    });
    return *this;
  }

  const BasicView& reset() const& {
    operations_inner(INIT, NPOS, [](std::size_t init, Iterator& cur_point, std::size_t size) {
      (*cur_point).setSubWord(0, size);
      return init;
    });
    return *this;
  }

  bool all() const {
    return operations_inner(true, false, [](bool, Iterator& cur_point, std::size_t size) {
      word curWord = (*cur_point).getSubWord(size);
      return curWord == utility::mask_n_ones(size);
    });
  }

  bool any() const {
    return operations_inner(false, true, [](bool, Iterator& cur_point, std::size_t size) {
      word curWord = (*cur_point).getSubWord(size);
      return curWord != 0;
    });
  }

  std::size_t count() const {
    return operations_inner(INIT, NPOS, [](std::size_t cur, Iterator& cur_point, std::size_t size) {
      cur += std::popcount((*cur_point).getSubWord(size));
      return cur;
    });
  }

private:
  Iterator _begin;
  Iterator _end;

  template <typename U, typename F>
  U operations_inner(U init, U exit_value, F functor) const {
    if (empty()) {
      return init;
    }

    // обрабатываем префикс
    Iterator beg = begin();
    std::size_t shift = std::min((*beg).getShift(), size());
    init = functor(init, beg, shift);
    beg += shift;

    // обрабатываем целыми word`ами
    while (end() - beg >= WORD_SIZE && init != exit_value) {
      init = functor(init, beg, WORD_SIZE);
      beg += WORD_SIZE;
    }

    // обрабатываем суффикс
    if (beg < end() && init != exit_value) {
      init = functor(init, beg, end() - beg);
    }
    return init;
  }
};

} // namespace ct

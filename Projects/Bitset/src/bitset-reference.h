#pragma once

#include "word.h"

namespace ct {
template <typename T>
class BasicReference {
public:
  BasicReference() = delete;

  BasicReference(T& word, std::size_t index)
      : _word(word)
      , _index(index) {}

  operator BasicReference<const T>() const {
    return BasicReference<const T>(_word, _index);
  }

  operator bool() const {
    return (_word & (ONE << _index)) != 0;
  }

  BasicReference& operator=(bool value) {
    if (value) {
      _word |= ONE << _index;
    } else {
      _word &= ~(ONE << _index);
    }
    return *this;
  }

  void flip() const {
    _word ^= ONE << _index;
  }

  // нужно для view

  T getSubWord(std::size_t n) const { // возвращает срез битов с _index длинной n
    return (_word >> _index) & utility::mask_n_ones(n);
  }

  void setSubWord(word value, std::size_t n) { // изменяет подотрезок с  _index длинной n на value
    if (n == WORD_SIZE) {
      _word = value;
      return;
    }
    word mask = utility::mask_n_ones(_index);
    if (_index + n != WORD_SIZE) {
      mask += (utility::mask_n_ones(WORD_SIZE - _index - n) << (_index + n));
    }
    _word &= mask;
    _word |= value << _index;
  }

  std::size_t getShift() const { // возвращает число бит до конца word`a
    return WORD_SIZE - _index;
  }

private:
  T& _word;
  std::size_t _index;
};

} // namespace ct

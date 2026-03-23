#include "bitset.h"

#include "bitset-iterator.h"
#include "bitset-reference.h"
#include "bitset-view.h"
#include "word.h"

#include <iostream>
#include <numeric>

namespace ct {
// Constructors

BitSet::BitSet()
    : _size(0)
    , _data(nullptr) {}

BitSet::BitSet(std::size_t size)
    : _size(size)
    , _data(size != 0 ? new word[(size + WORD_SIZE - 1) / WORD_SIZE] : nullptr) {}

BitSet::BitSet(std::size_t size, bool value)
    : BitSet(size) {
  if (value) {
    set();
  } else {
    reset();
  }
}

BitSet::BitSet(const BitSet& other)
    : BitSet(other._size) {
  copy(other.begin(), other.end());
}

BitSet::BitSet(std::string_view str)
    : BitSet(str.size()) {
  copy(str);
}

BitSet::BitSet(const ConstView& other)
    : BitSet(other.size()) {
  copy(other.begin(), other.end());
}

BitSet::BitSet(ConstIterator first, ConstIterator last)
    : BitSet(last - first) {
  copy(first, last);
}

BitSet& BitSet::operator=(const BitSet& other) & {
  if (this != &other) {
    if (size() == other.size()) {
      copy(other.begin(), other.end());
    } else {
      BitSet tmp(other);
      swap(tmp);
    }
  }
  return *this;
}

BitSet& BitSet::operator=(std::string_view str) & {
  if (size() == str.size()) {
    copy(str);
  } else {
    BitSet tmp(str);
    swap(tmp);
  }
  return *this;
}

BitSet& BitSet::operator=(const ConstView& other) & {
  if (size() == other.size()) {
    copy(other.begin(), other.end());
  } else {
    BitSet tmp(other);
    swap(tmp);
  }
  return *this;
}

BitSet::~BitSet() {
  delete[] _data;
}

void BitSet::swap(BitSet& other) {
  std::swap(_size, other._size);
  std::swap(_data, other._data);
}

// Size

std::size_t BitSet::size() const {
  return _size;
}

bool BitSet::empty() const {
  return size() == 0;
}

// Elements access

BitSet::Reference BitSet::operator[](std::size_t index) {
  return Reference(_data[index / WORD_SIZE], index % WORD_SIZE);
}

BitSet::ConstReference BitSet::operator[](std::size_t index) const {
  return ConstReference(_data[index / WORD_SIZE], index % WORD_SIZE);
}

BitSet::Iterator BitSet::begin() {
  return Iterator(_data, 0);
}

BitSet::ConstIterator BitSet::begin() const {
  return ConstIterator(_data, 0);
}

BitSet::Iterator BitSet::end() {
  return begin() + size();
}

BitSet::ConstIterator BitSet::end() const {
  return begin() + size();
}

// Modifying operations

BitSet& BitSet::operator&=(const ConstView& other) & {
  View view = *this;
  view &= other;
  return *this;
}

BitSet& BitSet::operator|=(const ConstView& other) & {
  View view = *this;
  view |= other;
  return *this;
}

BitSet& BitSet::operator^=(const ConstView& other) & {
  View view = *this;
  view ^= other;
  return *this;
}

BitSet& BitSet::operator<<=(std::size_t count) & {
  return *this = *this << count;
}

BitSet& BitSet::operator>>=(std::size_t count) & {
  return *this = *this >> count;
}

BitSet& BitSet::flip() & {
  View view = *this;
  view.flip();
  return *this;
}

BitSet& BitSet::set() & {
  View view = *this;
  view.set();
  return *this;
}

BitSet& BitSet::reset() & {
  View view = *this;
  view.reset();
  return *this;
}

bool BitSet::all() const {
  ConstView view = *this;
  return view.all();
}

bool BitSet::any() const {
  ConstView view = *this;
  return view.any();
}

std::size_t BitSet::count() const {
  ConstView view = *this;
  return view.count();
}

// Views

BitSet::operator View() {
  return View(begin(), end());
}

BitSet::operator ConstView() const {
  return ConstView(begin(), end());
}

BitSet::View BitSet::subview(std::size_t offset, std::size_t count) {
  View view = *this;
  return view.subview(offset, count);
}

BitSet::ConstView BitSet::subview(std::size_t offset, std::size_t count) const {
  ConstView view = *this;
  return view.subview(offset, count);
}

// Private functions

void BitSet::copy(ConstIterator begin, ConstIterator end) {
  if (empty()) {
    return;
  }
  std::size_t shift = (*begin).getShift();
  std::size_t cur_it = 0;
  while (end - begin >= WORD_SIZE) {
    word suffix = (*begin).getSubWord(shift);
    begin += shift;
    if (shift == WORD_SIZE) {
      _data[cur_it] = suffix;
    } else {
      word prefix = (*begin).getSubWord(WORD_SIZE - shift);
      _data[cur_it] = suffix + (prefix << shift);
    }
    ++cur_it;
    begin += WORD_SIZE - shift;
  }

  if (begin < end) {
    shift = std::min((*begin).getShift(), static_cast<std::size_t>(end - begin));
    _data[cur_it] = (*begin).getSubWord(shift);
    begin += shift;
    if (begin < end) {
      _data[cur_it] += (*begin).getSubWord(end - begin) << shift;
    }
  }
}

void BitSet::copy(std::string_view str) {
  for (std::size_t i = 0; i < size(); ++i) {
    (*this)[i] = (str[i] == '1');
  }
}

// Bit Operations

BitSet operator&(const BitSet& lhs, const BitSet& rhs) {
  BitSet tmp(lhs);
  tmp &= rhs;
  return tmp;
}

BitSet operator|(const BitSet& lhs, const BitSet& rhs) {
  BitSet tmp(lhs);
  tmp |= rhs;
  return tmp;
}

BitSet operator^(const BitSet& lhs, const BitSet& rhs) {
  BitSet tmp(lhs);
  tmp ^= rhs;
  return tmp;
}

BitSet operator~(const BitSet& bs) {
  return ~bs.subview();
}

BitSet operator<<(const BitSet& bs, std::size_t count) {
  return bs.subview() << count;
}

BitSet operator>>(const BitSet& bs, std::size_t count) {
  return bs.subview() >> count;
}

// Free functions

bool operator==(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs) {
  return operation_inner(
      lhs.begin(),
      lhs.end(),
      rhs.begin(),
      rhs.end(),
      [](BitSet::ConstIterator& lhs_cur, word other, std::size_t size) { return (*lhs_cur).getSubWord(size) == other; }
  );
}

bool operator!=(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs) {
  return !(lhs == rhs);
}

bool operator==(const BitSet& lhs, const BitSet& rhs) {
  BitSet::ConstView lhs_view = lhs.subview();
  BitSet::ConstView rhs_view = rhs.subview();
  return lhs_view == rhs_view;
}

bool operator!=(const BitSet& lhs, const BitSet& rhs) {
  return !(lhs == rhs);
}

bool operator==(const BitSet::ConstView& lhs, const BitSet& rhs) {
  BitSet::ConstView rhs_view = rhs.subview();
  return lhs == rhs_view;
}

bool operator!=(const BitSet::ConstView& lhs, const BitSet& rhs) {
  return !(lhs == rhs);
}

bool operator==(const BitSet& lhs, const BitSet::ConstView& rhs) {
  BitSet::ConstView lhs_view = lhs.subview();
  return lhs_view == rhs;
}

bool operator!=(const BitSet& lhs, const BitSet::ConstView& rhs) {
  return !(lhs == rhs);
}

std::string to_string(const BitSet::ConstView& view) {
  std::string result;
  result.reserve(view.size());
  std::ranges::transform(view, std::back_inserter(result), [](bool element) { return element ? '1' : '0'; });
  return result;
}

std::ostream& operator<<(std::ostream& out, const BitSet::ConstView& view) {
  std::ranges::transform(view, std::ostream_iterator<char>(out), [](bool element) { return element ? '1' : '0'; });
  return out;
}

std::string to_string(const BitSet& bs) {
  return to_string(bs.subview());
}

std::ostream& operator<<(std::ostream& out, const BitSet& bs) {
  out << bs.subview();
  return out;
}

void swap(BitSet& lhs, BitSet& rhs) {
  lhs.swap(rhs);
}

// Operations from views

BitSet operator&(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs) {
  BitSet tmp(lhs);
  tmp &= rhs;
  return tmp;
}

BitSet operator|(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs) {
  BitSet tmp(lhs);
  tmp |= rhs;
  return tmp;
}

BitSet operator^(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs) {
  BitSet tmp(lhs);
  tmp ^= rhs;
  return tmp;
}

BitSet operator<<(const BitSet::ConstView& bs, std::size_t count) {
  BitSet tmp(bs.size() + count, false);
  BitSet::View subView = tmp.subview(0, bs.size());
  subView |= bs;
  return tmp;
}

BitSet operator>>(const BitSet::ConstView& bs, std::size_t count) {
  BitSet tmp(bs.size() - std::min(count, bs.size()), false);
  BitSet::ConstView subView = bs.subview(0, tmp.size());
  tmp |= subView;
  return tmp;
}

template <typename func>
void bit_operation(const BitSet::View& lhs, const BitSet::ConstView& rhs, func op) {
  operation_inner(
      lhs.begin(),
      lhs.end(),
      rhs.begin(),
      rhs.end(),
      [op](BitSet::Iterator& lhs_cur, word other, std::size_t size) {
        word res = op((*lhs_cur).getSubWord(size), other);
        (*lhs_cur).setSubWord(res, size);
        return true;
      }
  );
}

template <typename LhsIt, typename RhsIt, typename F>
bool operation_inner(LhsIt lhs_beg, LhsIt lhs_end, RhsIt rhs_beg, RhsIt rhs_end, F functor) {
  if (lhs_end - lhs_beg != rhs_end - rhs_beg) {
    return false;
  }
  if (lhs_end - lhs_beg == 0) {
    return true;
  }

  // обрабатываем префикс (я хочу чтобы после его обработки lhs_beg указывал на начало word`а)
  std::size_t lhs_shift = std::min((*lhs_beg).getShift(), static_cast<std::size_t>(lhs_end - lhs_beg));
  std::size_t rhs_shift = std::min((*rhs_beg).getShift(), static_cast<std::size_t>(rhs_end - rhs_beg));
  if (lhs_shift > rhs_shift) {
    word rhs_word = (*rhs_beg).getSubWord(rhs_shift);
    rhs_beg += rhs_shift;
    rhs_word += (*rhs_beg).getSubWord(lhs_shift - rhs_shift) << rhs_shift;
    if (!functor(lhs_beg, rhs_word, lhs_shift)) {
      return false;
    }
    rhs_beg += lhs_shift - rhs_shift;
  } else {
    if (!functor(lhs_beg, (*rhs_beg).getSubWord(lhs_shift), lhs_shift)) {
      return false;
    }
    rhs_beg += lhs_shift;
  }
  lhs_beg += lhs_shift;
  if (lhs_beg == lhs_end) {
    return true;
  }

  // обрабатываем целыми word`ами
  std::size_t shift = (*rhs_beg).getShift(); // сколько битов не хватает rhs до начала нового word`a
  while (lhs_end - lhs_beg >= WORD_SIZE) {
    if (!functor(lhs_beg, (*rhs_beg).getSubWord(shift), shift)) {
      return false;
    }
    rhs_beg += shift;
    lhs_beg += shift;
    if (shift != WORD_SIZE && !functor(lhs_beg, (*rhs_beg).getSubWord(WORD_SIZE - shift), WORD_SIZE - shift)) {
      return false;
    }
    rhs_beg += WORD_SIZE - shift;
    lhs_beg += WORD_SIZE - shift;
  }

  // нам нужно обработать оставшийся суффикс
  // давайте просто сделаем это также как с префиксом
  // когда мы запустимся рекурсивно мы как раз это и сделаем
  return operation_inner(lhs_beg, lhs_end, rhs_beg, rhs_end, functor);
}

const BitSet::View& operator&=(const BitSet::View& lhs, const BitSet::ConstView& rhs) {
  bit_operation(lhs, rhs, std::bit_and<word>());
  return lhs;
}

const BitSet::View& operator|=(const BitSet::View& lhs, const BitSet::ConstView& rhs) {
  bit_operation(lhs, rhs, std::bit_or<word>());
  return lhs;
}

const BitSet::View& operator^=(const BitSet::View& lhs, const BitSet::ConstView& rhs) {
  bit_operation(lhs, rhs, std::bit_xor<word>());
  return lhs;
}

BitSet operator~(const BitSet::ConstView& view) {
  BitSet tmp(view);
  tmp.flip();
  return tmp;
}

} // namespace ct

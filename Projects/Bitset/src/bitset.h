#pragma once

#include "bitset-iterator.h"
#include "bitset-reference.h"
#include "bitset-view.h"
#include "word.h"

#include <string_view>

namespace ct {

class BitSet {
public:
  using Value = bool;
  using Word = word;
  using Reference = BasicReference<Word>;
  using ConstReference = BasicReference<const Word>;
  using Iterator = BasicIterator<Word>;
  using ConstIterator = BasicIterator<const Word>;
  using View = BasicView<Word>;
  using ConstView = BasicView<const Word>;
  static constexpr std::size_t NPOS = -1;

  BitSet();
  BitSet(std::size_t size, bool value);
  BitSet(const BitSet& other);
  explicit BitSet(std::string_view str);
  explicit BitSet(const ConstView& other);
  BitSet(ConstIterator first, ConstIterator last);

  BitSet& operator=(const BitSet& other) &;
  BitSet& operator=(std::string_view str) &;
  BitSet& operator=(const ConstView& other) &;

  ~BitSet();

  void swap(BitSet& other);

  // Size

  std::size_t size() const;
  bool empty() const;

  // Elements access

  Reference operator[](std::size_t index);
  ConstReference operator[](std::size_t index) const;

  Iterator begin();
  ConstIterator begin() const;

  Iterator end();
  ConstIterator end() const;

  // Modifying operations

  BitSet& operator&=(const ConstView& other) &;
  BitSet& operator|=(const ConstView& other) &;
  BitSet& operator^=(const ConstView& other) &;
  BitSet& operator<<=(std::size_t count) &;
  BitSet& operator>>=(std::size_t count) &;
  BitSet& flip() &;

  BitSet& set() &;
  BitSet& reset() &;

  bool all() const;
  bool any() const;
  std::size_t count() const;

  // Views

  operator ConstView() const;
  operator View();

  View subview(std::size_t offset = 0, std::size_t count = NPOS);
  ConstView subview(std::size_t offset = 0, std::size_t count = NPOS) const;

private:
  // Private functions

  BitSet(std::size_t size);

  void copy(ConstIterator begin, ConstIterator end);
  void copy(std::string_view str);

  std::size_t _size;
  word* _data;
};

// Bit operations

BitSet operator&(const BitSet& lhs, const BitSet& rhs);
BitSet operator|(const BitSet& lhs, const BitSet& rhs);
BitSet operator^(const BitSet& lhs, const BitSet& rhs);
BitSet operator~(const BitSet& bs);
BitSet operator<<(const BitSet& bs, std::size_t count);
BitSet operator>>(const BitSet& bs, std::size_t count);

// Free functions

bool operator==(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs);
bool operator!=(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs);
bool operator==(const BitSet& lhs, const BitSet& rhs);
bool operator!=(const BitSet& lhs, const BitSet& rhs);
bool operator==(const BitSet::ConstView& lhs, const BitSet& rhs);
bool operator!=(const BitSet::ConstView& lhs, const BitSet& rhs);
bool operator==(const BitSet& lhs, const BitSet::ConstView& rhs);
bool operator!=(const BitSet& lhs, const BitSet::ConstView& rhs);
std::string to_string(const BitSet::ConstView& view);
std::ostream& operator<<(std::ostream& out, const BitSet::ConstView& view);
std::string to_string(const BitSet& bs);
std::ostream& operator<<(std::ostream& out, const BitSet& bs);
void swap(BitSet& lhs, BitSet& rhs);

// Operations from views
template <typename func>
void bit_operation(const BitSet::View& lhs, const BitSet::ConstView& rhs, func op);
template <typename LhsIt, typename RhsIt, typename F>
bool operation_inner(LhsIt lhs_beg, LhsIt lhs_end, RhsIt rhs_beg, RhsIt rhs_end, F functor);
BitSet operator&(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs);
BitSet operator|(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs);
BitSet operator^(const BitSet::ConstView& lhs, const BitSet::ConstView& rhs);
BitSet operator<<(const BitSet::ConstView& bs, std::size_t count);
BitSet operator>>(const BitSet::ConstView& bs, std::size_t count);
const BitSet::View& operator&=(const BitSet::View& lhs, const BitSet::ConstView& rhs);
const BitSet::View& operator|=(const BitSet::View& lhs, const BitSet::ConstView& rhs);
const BitSet::View& operator^=(const BitSet::View& lhs, const BitSet::ConstView& rhs);
BitSet operator~(const BitSet::ConstView& view);

} // namespace ct

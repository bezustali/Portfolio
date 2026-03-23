#pragma once

#include <cstddef>
#include <cstdint>
#include <limits>

namespace ct {
using word = std::uint64_t;
static constexpr std::ptrdiff_t WORD_SIZE = std::numeric_limits<word>::digits;
static constexpr word MAX_WORD = std::numeric_limits<word>::max();
static constexpr word ONE = 1;

namespace utility {
inline word mask_n_ones(std::size_t n) {
  if (n == WORD_SIZE) {
    return MAX_WORD;
  } else {
    return (ONE << n) - 1;
  }
}
} // namespace utility
} // namespace ct

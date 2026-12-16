#pragma once

#include <cstdlib>
#include <iostream>
#include <optional>
#include <string>
#include <string_view>

namespace pdfrest {

inline std::optional<std::string> cloud_api_origin() {
    const char *configured = std::getenv("PDFREST_URL");
    std::string_view origin = configured ? configured : "";
    if (origin.empty()) {
        return "https://api.pdfrest.com";
    }

    while (origin.ends_with('/')) {
        origin.remove_suffix(1);
    }
    if (origin == "https://api.pdfrest.com") {
        return "https://api.pdfrest.com";
    }
    if (origin == "https://eu-api.pdfrest.com") {
        return "https://eu-api.pdfrest.com";
    }

    std::cerr << "PDFREST_URL must be https://api.pdfrest.com or "
                 "https://eu-api.pdfrest.com.\n";
    return std::nullopt;
}

}  // namespace pdfrest

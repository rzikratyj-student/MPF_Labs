package sumdu.edu.ua.web.http;

import sumdu.edu.ua.web.error.BadRequestException;

final class Params {

    private Params() {
    }

    static int intOr(String value, int def, String name) {
        if (value == null || value.isBlank()) {
            return def;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new BadRequestException(name + " must be a number");
        }
    }

    static long id(String value, String name) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new BadRequestException(name + " must be a number");
        }
    }
}

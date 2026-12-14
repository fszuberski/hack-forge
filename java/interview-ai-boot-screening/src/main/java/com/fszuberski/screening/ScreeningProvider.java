package com.fszuberski.screening;

interface ScreeningProvider {
    enum Result { CLEAR, MATCH }

    class Offline extends RuntimeException {}

    Result identity(String reference);
    Result registry(String reference);
}

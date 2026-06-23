package com.ludo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class MoveRequest {

    @Min(0) @Max(3)
    private int tokenIndex;   // which of the 4 tokens to move (0–3)

    public int  getTokenIndex()              { return tokenIndex; }
    public void setTokenIndex(int tokenIndex){ this.tokenIndex = tokenIndex; }
}

package com.fourbyteworks.botsos.bot.dto;

import java.util.List;

public record PageResponse<T>(List<T> items, String next_cursor) {}
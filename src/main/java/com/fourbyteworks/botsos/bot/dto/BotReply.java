package com.fourbyteworks.botsos.bot.dto;

import java.util.List;

public record BotReply(
    String text,
    List<String> quickReplies // etiquetas de botones
) {
  public static BotReply of(String text, List<String> qr){ return new BotReply(text, qr); }
  public static BotReply of(String text){ return new BotReply(text, List.of()); }
}
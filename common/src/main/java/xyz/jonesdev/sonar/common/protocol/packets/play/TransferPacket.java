/*
 * Copyright (C) 2025 Sonar Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package xyz.jonesdev.sonar.common.protocol.packets.play;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;
import xyz.jonesdev.sonar.api.antibot.protocol.ProtocolVersion;
import xyz.jonesdev.sonar.common.protocol.SonarPacket;
import xyz.jonesdev.sonar.common.util.ProtocolUtil;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public final class TransferPacket implements SonarPacket {
  private String destinationHost;
  private int destinationPort;

  @Override
  public void encode(final ByteBuf byteBuf, final @NotNull ProtocolVersion protocolVersion) throws Exception {
    if (protocolVersion.greaterThanOrEquals(ProtocolVersion.MINECRAFT_26_4)) {
      final int queryIndex = destinationHost.indexOf('?');
      if (queryIndex >= 0) {
        ProtocolUtil.writeString(byteBuf, destinationHost.substring(0, queryIndex));
        ProtocolUtil.writeVarInt(byteBuf, destinationPort);

        String query = destinationHost.substring(queryIndex + 1);
        final int nullIndex = query.indexOf('\0');
        if (nullIndex >= 0) {
          query = query.substring(0, nullIndex);
        }

        final Map<String, String> properties = new LinkedHashMap<>();
        if (!query.isEmpty()) {
          for (final String entry : query.split("&")) {
            final int sep = entry.indexOf('=');
            try {
              final String key = URLDecoder.decode(sep >= 0 ? entry.substring(0, sep) : entry, StandardCharsets.UTF_8);
              if (!key.equals("_o")) {
                final String value = sep >= 0
                  ? URLDecoder.decode(entry.substring(sep + 1), StandardCharsets.UTF_8) : "";
                properties.put(key, value);
              }
            } catch (IllegalArgumentException ignored) {
              // Ignore malformed query parameter
            }
          }
        }

        ProtocolUtil.writeVarInt(byteBuf, properties.size());
        for (final Map.Entry<String, String> property : properties.entrySet()) {
          ProtocolUtil.writeString(byteBuf, property.getKey());
          ProtocolUtil.writeString(byteBuf, property.getValue());
        }
        return;
      }

      ProtocolUtil.writeString(byteBuf, destinationHost);
      ProtocolUtil.writeVarInt(byteBuf, destinationPort);
      ProtocolUtil.writeVarInt(byteBuf, 0); // empty properties map
      return;
    }

    ProtocolUtil.writeString(byteBuf, destinationHost);
    ProtocolUtil.writeVarInt(byteBuf, destinationPort);
  }

  @Override
  public void decode(final ByteBuf byteBuf, final @NotNull ProtocolVersion protocolVersion) {
    throw new UnsupportedOperationException();
  }
}

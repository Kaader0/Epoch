package com.redabysslucia.dragonrise_reforge.network;

import com.redabysslucia.dragonrise_reforge.network.message.OwnBombMessage;
import com.redabysslucia.dragonrise_reforge.network.message.R6DroneControlMessage;
import com.redabysslucia.dragonrise_reforge.network.message.RemoteSeatSwitchMessage;
import com.redabysslucia.dragonrise_reforge.network.message.RemoteSeatSyncMessage;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModNetwork {
   private static final String PROTOCOL_VERSION = "1";

   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToServer(EngineChangeModeMessage.TYPE, EngineChangeModeMessage.STREAM_CODEC, EngineChangeModeMessage::handle);
      registrar.playToServer(R6DroneControlMessage.TYPE, R6DroneControlMessage.STREAM_CODEC, R6DroneControlMessage::handle);
      registrar.playToServer(RemoteSeatSwitchMessage.TYPE, RemoteSeatSwitchMessage.STREAM_CODEC, RemoteSeatSwitchMessage::handle);
      registrar.playToClient(OwnBombMessage.TYPE, OwnBombMessage.STREAM_CODEC, OwnBombMessage::handle);
      registrar.playToClient(RemoteSeatSyncMessage.TYPE, RemoteSeatSyncMessage.STREAM_CODEC, RemoteSeatSyncMessage::handle);
   }
}

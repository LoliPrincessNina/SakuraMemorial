package com.loliprincessnina.sakuramemorial.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                AdjustDrivePriorityPayload.TYPE,
                AdjustDrivePriorityPayload.STREAM_CODEC,
                AdjustDrivePriorityPayload::handle
        );
        registrar.playToServer(
                SetDrivePriorityPayload.TYPE,
                SetDrivePriorityPayload.STREAM_CODEC,
                SetDrivePriorityPayload::handle
        );
        registrar.playToServer(
                MachineAeExportPayload.TYPE,
                MachineAeExportPayload.STREAM_CODEC,
                MachineAeExportPayload::handle
        );
        registrar.playToServer(
                ClearMachineTankPayload.TYPE,
                ClearMachineTankPayload.STREAM_CODEC,
                ClearMachineTankPayload::handle
        );
        registrar.playToServer(
                InteractMachineTankPayload.TYPE,
                InteractMachineTankPayload.STREAM_CODEC,
                InteractMachineTankPayload::handle
        );
        registrar.playToServer(
                ConfigureMachineIoPayload.TYPE,
                ConfigureMachineIoPayload.STREAM_CODEC,
                ConfigureMachineIoPayload::handle
        );
        registrar.playToServer(
                SetModuleRecipeGroupPayload.TYPE,
                SetModuleRecipeGroupPayload.STREAM_CODEC,
                SetModuleRecipeGroupPayload::handle
        );
        registrar.playToServer(
                SetMachineWhitelistPayload.TYPE,
                SetMachineWhitelistPayload.STREAM_CODEC,
                SetMachineWhitelistPayload::handle
        );
        registrar.playToServer(
                UpdateMemoryCardConfigPayload.TYPE,
                UpdateMemoryCardConfigPayload.STREAM_CODEC,
                UpdateMemoryCardConfigPayload::handle
        );
        registrar.playToServer(
                ApplyMemoryCardPayload.TYPE,
                ApplyMemoryCardPayload.STREAM_CODEC,
                ApplyMemoryCardPayload::handle
        );
    }
}

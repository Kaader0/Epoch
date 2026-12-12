package com.epoch.epochcore.mixin;

import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * TFC Registry API (needed by Astikor Carts TFC and Hot or Not) opens every mod file as a zip. In the dev client
 * Epoch Core is a classes folder, not a jar, and that crashed the game. Folders are now skipped (they hold no TFC
 * metals). Released jars never hit this.
 */
@Pseudo
@Mixin(targets = "tfcregistryapi.util.Helpers")
public class TfcRegistryApiDevFix {
    @Redirect(method = "lambda$discoverRegistryEnums$2", at = @At(value = "INVOKE",
            target = "Ljava/nio/file/FileSystems;newFileSystem(Ljava/nio/file/Path;Ljava/lang/ClassLoader;)Ljava/nio/file/FileSystem;"))
    private static FileSystem epoch$skipFolders(Path path, ClassLoader loader) throws IOException {
        if (Files.isDirectory(path)) throw new IOException("Epoch: skipped dev classes folder " + path);
        return FileSystems.newFileSystem(path, loader);
    }
}

<?php
/**
 * Placeholder AddIntDef.php for CloudVault.
 *
 * The official TDLib Android example includes AddIntDef.php, which post-processes
 * the generated TdApi.java to add @IntDef annotations to integer constants. This
 * placeholder is a no-op so that build-local.sh can run end-to-end; on a real
 * build machine, replace this file with the official AddIntDef.php from the
 * td/example/android directory of the pinned TDLib revision.
 *
 * The official script is part of tdlib/td (Boost Software License 1.0).
 */

$inputFile = $argv[1] ?? null;
if ($inputFile === null || !file_exists($inputFile)) {
    fwrite(STDERR, "AddIntDef.php: missing input file\n");
    exit(1);
}

// No-op: copy input to output unchanged. Real implementation adds @IntDef.
$content = file_get_contents($inputFile);
file_put_contents($inputFile, $content);
exit(0);

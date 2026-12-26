#!/usr/bin/env -S PYTHONPATH=../../../tools/extract-utils python3
#
# SPDX-FileCopyrightText: 2024 The LineageOS Project
# SPDX-License-Identifier: Apache-2.0
#

from extract_utils.file import File
from extract_utils.fixups_blob import (
    BlobFixupCtx,
    blob_fixup,
    blob_fixups_user_type,
)

from extract_utils.main import (
    ExtractUtils,
    ExtractUtilsModule,
)

def blob_fixup_test_flag(
    ctx: BlobFixupCtx,
    file: File,
    file_path: str,
    *args,
    **kargs,
):
    with open(file_path, 'rb+') as f:
        f.seek(1337)
        f.write(b'\x01')


blob_fixups: blob_fixups_user_type = {
    'vendor/bin/STFlashTool': blob_fixup()
        .add_needed('libbase_shim.so'),

    ('vendor/etc/libnfc-nci.conf' ,'vendor/etc/libnfc-hal-st.conf'): blob_fixup()
       .regex_replace('/data/nfc', '/data/vendor/nfc'),

    'vendor/etc/init/android.hardware.gnss-aidl-service-qti.rc': blob_fixup()
       .regex_replace(' vendor_ssgtzd', ''),

    'vendor/lib64/hw/audio.primary.bengal.so': blob_fixup()
        .add_needed('libstagefright_foundation-v33.so'),

    'vendor/bin/hw/android.hardware.security.keymint-service-qti': blob_fixup()
        .add_needed('android.hardware.security.rkp-V3-ndk.so'),

    ('vendor/lib64/libqcrilNr.so', 'vendor/lib64/libril-db.so', 'vendor/etc/qcril_database/upgrade/config/6.0_config.sql'): blob_fixup()
        .binary_regex_replace(rb'persist\.vendor\.radio\.poweron_opt', rb'persist.vendor.radio.poweron_ign'),

    # Read the ALAC header in big-endian order, as AOSP and Media3 send it.
    'vendor/lib64/libqc2audio_swaudiocodec.so': blob_fixup()
        .sig_replace(
            'C8 02 40 B9 68 03 00 B9 C8 12 40 39 68 13 00 39 '
            'C8 16 40 39 68 17 00 39 C8 1A 40 39 68 1B 00 39 '
            'C8 1E 40 39 68 1F 00 39 C8 22 40 39 68 23 00 39 '
            'C8 26 40 39 68 27 00 39 C8 16 40 79 68 17 00 79 '
            'C8 0E 40 B9 68 0F 00 B9 C8 12 40 B9 68 13 00 B9 '
            'C8 16 40 B9 68 17 00 B9',
            'C8 02 40 B9 08 09 C0 5A 68 03 00 B9 C8 42 40 F8 '
            '68 43 00 F8 C8 16 40 79 08 05 C0 5A 68 17 00 79 '
            'C8 0E 40 B9 08 09 C0 5A 68 0F 00 B9 C8 12 40 B9 '
            '08 09 C0 5A 68 13 00 B9 C8 16 40 B9 08 09 C0 5A '
            '68 17 00 B9 1F 20 03 D5 1F 20 03 D5 1F 20 03 D5 '
            '1F 20 03 D5 1F 20 03 D5',
        ),

    'vendor/lib64/vendor.libdpmframework.so': blob_fixup()
        .add_needed('libhidlbase_shim.so'),

    'vendor/etc/seccomp_policy/c2audio.vendor.ext-arm64.policy': blob_fixup()
        .add_line_if_missing('setsockopt: 1'),
    'system_ext/lib64/vendor.qti.hardware.qccsyshal@1.2-halimpl.so': blob_fixup()
        .replace_needed('libprotobuf-cpp-full.so', 'libprotobuf-cpp-full-fromvendor.so'),
    (
        'vendor/lib64/camera/components/com.qti.node.dewarp.so',
        'vendor/lib64/camera/components/com.vidhance.node.processing.so',
    ): blob_fixup()
        .replace_needed('libui.so', 'libui-v34.so'),

}

module = ExtractUtilsModule(
    'tapas',
    'xiaomi',
    blob_fixups=blob_fixups,
    check_elf=False,
)

if __name__ == '__main__':
    utils = ExtractUtils.device(module)
    utils.run()

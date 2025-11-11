# See https://git.yoctoproject.org/poky/tree/meta/files/common-licenses
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit module update-rc.d

SRC_URI = "git://github.com/cu-ecen-aeld/assignments-3-and-later-ryed5569.git;protocol=ssh;branch=master"

PV = "1.0+git${SRCPV}"
SRCREV = "${AUTOREV}"
#SRCREV = "e586468f8b3e33954ebcba8d377429a6214949d0"


S = "${WORKDIR}/git/aesd-char-driver"

# Build only the chardriver subtree
EXTRA_OEMAKE = " -C ${STAGING_KERNEL_DIR} M=${S}/ \
                 EXTRA_CFLAGS='-I${S}/include -I${S}/'"

INITSCRIPT_PACKAGES = "${PN}"
INSTALL_MOD_DIR = "extra"
INITSCRIPT_NAME = "aesd-chardriver-start-stop"
INITSCRIPT_PARAMS = "defaults 98"
# Start late, stop early
#INITSCRIPT_PARAMS = "start 98 2 3 4 5 . stop 02 0 1 6 ."

FILES:${PN} += "${libdir}/modules/${KERNEL_VERSION}/extra/aesdchar.ko \
                ${sbindir}/aesdchar-load \
                ${sbindir}/aesdchar-unload \
                ${sysconfdir}/init.d/aesd-chardriver-start-stop"

RPROVIDES:${PN} += "aesd-chardriver"

do_install:append() {
    # .ko
    install -d ${D}${libdir}/modules/${KERNEL_VERSION}/extra/
	install -m 0644 ${S}/aesdchar.ko ${D}${libdir}/modules/${KERNEL_VERSION}/extra/

    # helper scripts
    install -d ${D}${sbindir}
    install -m 0755 ${S}/aesdchar_load   ${D}${sbindir}/aesdchar-load
    install -m 0755 ${S}/aesdchar_unload ${D}${sbindir}/aesdchar-unload

    # SysV init script
    install -d ${D}${sysconfdir}/init.d
    install -m 0755 ${S}/aesd-chardriver-start-stop ${D}${sysconfdir}/init.d/
}
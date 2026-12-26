#! /vendor/bin/sh
#=============================================================================
# Copyright (c) 2019-2022 Qualcomm Technologies, Inc.
# All Rights Reserved.
# Confidential and Proprietary - Qualcomm Technologies, Inc.
#=============================================================================

VENDOR_DIR="/vendor/lib/modules"
VENDOR_DLKM_DIR="/vendor_dlkm/lib/modules"

MODPROBE="/vendor/bin/modprobe"

# "--wait": give the other run time to load the drivers, 50 checks of 0.2 seconds.
# Always ends with success, so that the boot goes on whatever happened.
if [ "$1" = "--wait" ]; then
	tries=0
	while [ "$(getprop vendor.all.modules.ready)" != "1" ]; do
		if [ ${tries} -ge 50 ]; then
			echo "vendor_modprobe: drivers not ready after ${tries} checks, going on" > /dev/kmsg
			exit 0
		fi
		tries=$((tries + 1))
		sleep 0.2
	done
	echo "vendor_modprobe: drivers ready after ${tries} checks" > /dev/kmsg
	exit 0
fi

# vendor modules partition could be /vendor/lib/modules or /vendor_dlkm/lib/modules
POSSIBLE_DIRS="${VENDOR_DLKM_DIR} ${VENDOR_DIR}"
audio_arch=`getprop ro.boot.audio`

for dir in ${POSSIBLE_DIRS} ;
do
	if [ ! -e ${dir}/modules.load ]; then
		continue
	fi

	if [ "$audio_arch" == "audioreach" ]; then
		if [ -e ${dir}/modules.audio.ar.blocklist ]; then
			audio_blocklist_expr="$(sed -n -e 's/blocklist \(.*\)/\1/p' ${dir}/modules.audio.ar.blocklist | sed -e 's/-/_/g' -e 's/^/-e /')"
		else
			audio_blocklist_expr="-e %"
		fi
	else
		if [ -e ${dir}/modules.audio.legacy.blocklist ]; then
			audio_blocklist_expr="$(sed -n -e 's/blocklist \(.*\)/\1/p' ${dir}/modules.audio.legacy.blocklist | sed -e 's/-/_/g' -e 's/^/-e /')"
		else
			audio_blocklist_expr="-e %"
		fi
	fi

	if [ -e ${dir}/modules.blocklist ]; then
		blocklist_expr="$(sed -n -e 's/blocklist \(.*\)/\1/p' ${dir}/modules.blocklist | sed -e 's/-/_/g' -e 's/^/-e /')"
	else
		# Use pattern that won't be found in modules list so that all modules pass through grep below
		blocklist_expr="-e %"
	fi
	# Filter out modules in blocklist - we would see unnecessary errors otherwise
	load_modules=$(cat ${dir}/modules.load | grep -w -v ${blocklist_expr} | grep -w -v ${audio_blocklist_expr})
	first_module=$(echo ${load_modules} | cut -d " " -f1)
	other_modules=$(echo ${load_modules} | cut -d " " -f2-)
	if ! ${MODPROBE} -b -s -d ${dir} -a ${first_module} > /dev/null ; then
		continue
	fi
	# load modules individually in case one of them fails to init
	for module in ${other_modules}; do
		(
			${MODPROBE} -b -d ${dir} -a ${module} > /dev/null && exit
			echo "vendor_modprobe: ${module} failed, trying again" > /dev/kmsg
			sleep 1
			if ${MODPROBE} -b -s -d ${dir} -a ${module} > /dev/null ; then
				echo "vendor_modprobe: ${module} loaded on the second try" > /dev/kmsg
			else
				echo "vendor_modprobe: ${module} failed twice" > /dev/kmsg
			fi
		) &
	done

	wait

	setprop vendor.all.modules.ready 1
	exit 0
done

exit 1

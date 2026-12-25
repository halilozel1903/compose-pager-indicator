#!/usr/bin/env bash
# Captures README screenshots of the sample app on a running emulator.
# The sample shows generated demo content only (Canvas illustrations, placeholder onboarding text and "Demo N" labels),
# so nothing is loaded from the network. It opens each screen from the `scene` extra, moves its pagers to fixed
# positions (mid-swipe at page 3 + 0.4 for the styles, page 18 + 0.3 for the 40 page pager) and logs SCENE_READY once
# the screen has settled. Story pagers are paused in scenes. A scene that logs SCENE_FAILED or never becomes ready
# fails the run. Every capture is also checked for the expected text and for a blank image.
#
#   bash scripts/screenshots.sh tablet   # pixel_tablet in landscape: the gallery of indicator cards
#   bash scripts/screenshots.sh phone    # pixel_7: onboarding, all styles mid-swipe, and 40 pages
set -euo pipefail
source "$(dirname "$0")/screenshot-lib.sh"

device="${1:-phone}"

# The text each scene must show; the capture fails without it.
expected_text() {
  case "$1" in
    onboarding) echo "Dots that keep up" ;;
    styles) echo "Indicator styles" ;;
    many) echo "40 demo photos" ;;
    tablet-gallery) echo "Right to left" ;;
  esac
}

install_sample
set_night_mode light
if [ "$device" = tablet ]; then
  ensure_landscape
  fresh_launch --es scene tablet-gallery
  wait_for_scene tablet-gallery
  capture "tablet-gallery" "$(expected_text tablet-gallery)"
else
  for scene in onboarding styles many; do
    fresh_launch --es scene "$scene"
    wait_for_scene "$scene"
    capture "phone-$scene" "$(expected_text "$scene")"
  done
fi

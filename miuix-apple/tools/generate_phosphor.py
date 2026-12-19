#!/usr/bin/env python3
# Copyright 2026, compose-miuix-ui contributors
# SPDX-License-Identifier: Apache-2.0
"""Generate the Phosphor fallback data used by AppleSymbol on non-Apple platforms.

Inputs : an unpacked `@phosphor-icons/core` npm package (MIT licensed).
Outputs: apple/icon/PhosphorData.kt  (SVG path data per icon and weight)
         apple/symbol/SymbolNameMap.kt (SF Symbols name -> Phosphor name)

Usage:
    npm pack @phosphor-icons/core && tar xzf phosphor-icons-core-*.tgz
    python3 miuix-apple/tools/generate_phosphor.py --phosphor ./package

Edit MAPPING below to add symbols, then re-run. Names that do not exist in Phosphor are
reported and skipped.
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

HEADER = (
    "// Copyright 2026, compose-miuix-ui contributors\n"
    "// SPDX-License-Identifier: Apache-2.0\n"
)

# Phosphor weights shipped as data. Ultralight..medium -> regular, semibold..black -> bold.
WEIGHTS = ["regular", "bold", "fill"]

# SF Symbols base name = Phosphor icon name. A ".fill" suffix on the SF name selects the
# Phosphor "fill" weight automatically, so only base names are listed here.
MAPPING = """
house=house
magnifyingglass=magnifying-glass
gear=gear
gearshape=gear-six
slider.horizontal.3=sliders-horizontal
slider.vertical.3=sliders
line.3.horizontal=list
line.3.horizontal.decrease=funnel-simple
line.3.horizontal.decrease.circle=funnel
ellipsis=dots-three
ellipsis.circle=dots-three-circle
square.grid.2x2=squares-four
square.grid.3x3=grid-nine
list.bullet=list-bullets
list.number=list-numbers
list.dash=list-dashes
checklist=list-checks
sidebar.left=sidebar
person=user
person.circle=user-circle
person.crop.circle=user-circle
person.crop.square=user-square
person.2=users
person.3=users-three
person.badge.plus=user-plus
person.badge.minus=user-minus
person.text.rectangle=identification-card
figure.walk=person-simple-walk
figure.run=person-simple-run
figure.stand=person-simple
plus=plus
minus=minus
xmark=x
checkmark=check
plus.circle=plus-circle
minus.circle=minus-circle
xmark.circle=x-circle
checkmark.circle=check-circle
checkmark.square=check-square
xmark.square=x-square
plus.square=plus-square
minus.square=minus-square
checkmark.seal=seal-check
checkmark.shield=shield-check
exclamationmark.triangle=warning
exclamationmark.circle=warning-circle
exclamationmark.octagon=warning-octagon
questionmark.circle=question
info.circle=info
circle=circle
square=square
triangle=triangle
diamond=diamond
hexagon=hexagon
star=star
star.leadinghalf.filled=star-half
heart=heart
heart.slash=heart-break
flag=flag
bookmark=bookmark-simple
tag=tag
pin=push-pin
bolt=lightning
bolt.slash=lightning-slash
power=power
lightbulb=lightbulb
sparkles=sparkle
wand.and.stars=magic-wand
flame=fire
drop=drop
leaf=leaf
pawprint=paw-print
atom=atom
gift=gift
crown=crown
trophy=trophy
medal=medal
chevron.right=caret-right
chevron.left=caret-left
chevron.up=caret-up
chevron.down=caret-down
chevron.up.chevron.down=caret-up-down
chevron.right.circle=caret-circle-right
chevron.left.circle=caret-circle-left
chevron.up.circle=caret-circle-up
chevron.down.circle=caret-circle-down
chevron.left.forwardslash.chevron.right=code
arrow.left=arrow-left
arrow.right=arrow-right
arrow.up=arrow-up
arrow.down=arrow-down
arrow.up.right=arrow-up-right
arrow.up.left=arrow-up-left
arrow.down.right=arrow-down-right
arrow.down.left=arrow-down-left
arrow.left.circle=arrow-circle-left
arrow.right.circle=arrow-circle-right
arrow.up.circle=arrow-circle-up
arrow.down.circle=arrow-circle-down
arrow.clockwise=arrow-clockwise
arrow.counterclockwise=arrow-counter-clockwise
arrow.triangle.2.circlepath=arrows-clockwise
arrow.up.arrow.down=arrows-down-up
arrow.left.arrow.right=arrows-left-right
arrow.uturn.left=arrow-u-up-left
arrow.uturn.right=arrow-u-up-right
arrow.turn.up.left=arrow-bend-up-left
arrow.up.left.and.arrow.down.right=arrows-out-simple
arrow.down.right.and.arrow.up.left=arrows-in-simple
arrow.up.to.line=arrow-line-up
arrow.down.to.line=arrow-line-down
arrow.right.to.line=arrow-line-right
arrow.left.to.line=arrow-line-left
square.and.arrow.up=export
square.and.arrow.down=download-simple
tray=tray
tray.and.arrow.down=tray-arrow-down
tray.and.arrow.up=tray-arrow-up
rectangle.portrait.and.arrow.right=sign-out
rectangle.portrait.and.arrow.forward=sign-out
icloud=cloud
icloud.and.arrow.up=cloud-arrow-up
icloud.and.arrow.down=cloud-arrow-down
externaldrive=hard-drive
doc=file
doc.text=file-text
doc.on.doc=copy
doc.on.clipboard=clipboard-text
clipboard=clipboard
folder=folder
folder.badge.plus=folder-plus
paperclip=paperclip
link=link
trash=trash
pencil=pencil-simple
square.and.pencil=note-pencil
note.text=note
book=book-open
book.closed=book
books.vertical=books
newspaper=newspaper
archivebox=archive
scissors=scissors
paintbrush=paint-brush
paintpalette=palette
eyedropper=eyedropper
signature=signature
textformat=text-aa
bold=text-b
italic=text-italic
underline=text-underline
strikethrough=text-strikethrough
text.alignleft=text-align-left
text.aligncenter=text-align-center
text.alignright=text-align-right
text.justify=text-align-justify
character.cursor.ibeam=cursor-text
textformat.size=text-t
envelope=envelope
envelope.open=envelope-open
phone=phone
phone.arrow.up.right=phone-outgoing
phone.arrow.down.left=phone-incoming
message=chat-circle
bubble.left=chat
bubble.left.and.bubble.right=chats
text.bubble=chat-text
video=video-camera
mic=microphone
mic.slash=microphone-slash
speaker=speaker-none
speaker.wave.1=speaker-low
speaker.wave.2=speaker-high
speaker.slash=speaker-slash
bell=bell
bell.slash=bell-slash
bell.badge=bell-ringing
paperplane=paper-plane-tilt
at=at
number=hash
megaphone=megaphone
antenna.radiowaves.left.and.right=cell-signal-full
wifi=wifi-high
wifi.slash=wifi-slash
dot.radiowaves.left.and.right=broadcast
globe=globe
globe.americas=globe-hemisphere-west
safari=compass
map=map-trifold
location=navigation-arrow
mappin=map-pin
mappin.and.ellipse=map-pin-area
photo=image
photo.on.rectangle=images
camera=camera
camera.viewfinder=scan
barcode.viewfinder=scan
play=play
pause=pause
stop=stop
backward=rewind
forward=fast-forward
backward.end=skip-back
forward.end=skip-forward
shuffle=shuffle
repeat=repeat
repeat.1=repeat-once
music.note=music-note
music.note.list=playlist
headphones=headphones
film=film-strip
tv=television
play.circle=play-circle
pause.circle=pause-circle
stop.circle=stop-circle
waveform=waveform
gamecontroller=game-controller
ticket=ticket
popcorn=popcorn
clock=clock
calendar=calendar
calendar.badge.plus=calendar-plus
timer=timer
alarm=alarm
hourglass=hourglass
stopwatch=timer
clock.arrow.circlepath=clock-counter-clockwise
lock=lock
lock.open=lock-open
key=key
eye=eye
eye.slash=eye-slash
hand.raised=hand
hand.thumbsup=thumbs-up
hand.thumbsdown=thumbs-down
hand.wave=hand-waving
hands.clap=hands-clapping
face.smiling=smiley
brain=brain
eyes=eyes
shield=shield
touchid=fingerprint
sun.max=sun
sun.min=sun-dim
moon=moon
moon.stars=moon-stars
cloud=cloud
cloud.rain=cloud-rain
cloud.snow=cloud-snow
cloud.bolt=cloud-lightning
cloud.sun=cloud-sun
snowflake=snowflake
wind=wind
thermometer=thermometer
umbrella=umbrella
rainbow=rainbow
tree=tree
mountain.2=mountains
desktopcomputer=desktop
laptopcomputer=laptop
iphone=device-mobile
ipad=device-tablet
keyboard=keyboard
computermouse=mouse
printer=printer
display=monitor
applewatch=watch
airplane=airplane
car=car
bus=bus
bicycle=bicycle
tram=train
ferry=boat
battery.100=battery-full
battery.50=battery-medium
battery.25=battery-low
battery.0=battery-empty
battery.100.bolt=battery-charging
cpu=cpu
memorychip=memory
server.rack=hard-drives
qrcode=qr-code
barcode=barcode
gauge=gauge
speedometer=gauge
cart=shopping-cart
bag=shopping-bag
creditcard=credit-card
dollarsign.circle=currency-circle-dollar
banknote=money
percent=percent
wallet.pass=wallet
building.2=buildings
building.columns=bank
storefront=storefront
basket=basket
chart.bar=chart-bar
chart.line.uptrend.xyaxis=chart-line-up
chart.pie=chart-pie
chart.xyaxis.line=chart-line
waveform.path.ecg=heartbeat
cross.case=first-aid-kit
pills=pill
stethoscope=stethoscope
bandage=bandaids
syringe=syringe
wrench=wrench
hammer=hammer
screwdriver=screwdriver
ruler=ruler
scope=crosshair
binoculars=binoculars
puzzlepiece=puzzle-piece
cube=cube
shippingbox=package
cup.and.saucer=coffee
fork.knife=fork-knife
wineglass=wine
birthday.cake=cake
carrot=carrot
bed.double=bed
sofa=couch
graduationcap=graduation-cap
backpack=backpack
suitcase=suitcase
briefcase=briefcase
hanger=coat-hanger
tshirt=t-shirt
lamp.desk=lamp
washer=washing-machine
bathtub=bathtub
shower=shower
dog=dog
cat=cat
bird=bird
fish=fish
"""


def parse_paths(svg: str) -> list[str]:
    return re.findall(r'<path[^>]*\sd="([^"]+)"', svg)


def asset_file(root: Path, name: str, weight: str) -> Path:
    folder = root / "assets" / weight
    return folder / (f"{name}.svg" if weight == "regular" else f"{name}-{weight}.svg")


def kotlin_string(value: str) -> str:
    return '"' + value.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$") + '"'


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--phosphor", required=True, type=Path, help="unpacked @phosphor-icons/core package")
    parser.add_argument("--out", type=Path, default=Path(__file__).resolve().parent.parent)
    args = parser.parse_args()

    base = args.out / "src/commonMain/kotlin/top/yukonga/miuix/kmp/apple"
    pairs: list[tuple[str, str]] = []
    for line in MAPPING.strip().splitlines():
        sf, ph = line.strip().split("=")
        pairs.append((sf, ph))

    missing: list[str] = []
    kept: list[tuple[str, str]] = []
    data: dict[str, str] = {}
    for sf, ph in pairs:
        if not asset_file(args.phosphor, ph, "regular").exists():
            missing.append(f"{sf} -> {ph}")
            continue
        kept.append((sf, ph))
        for weight in WEIGHTS:
            key = f"{ph}:{weight}"
            if key in data:
                continue
            file = asset_file(args.phosphor, ph, weight)
            if not file.exists():
                continue
            paths = parse_paths(file.read_text())
            if not paths:
                print(f"no path data in {file}", file=sys.stderr)
                return 1
            data[key] = "|".join(paths)

    (base / "icon").mkdir(parents=True, exist_ok=True)
    (base / "symbol").mkdir(parents=True, exist_ok=True)

    with open(base / "icon/PhosphorData.kt", "w") as out:
        out.write(HEADER + "\n")
        out.write("package top.yukonga.miuix.kmp.apple.icon\n\n")
        out.write("/**\n * Generated by tools/generate_phosphor.py from Phosphor Icons (MIT, see THIRD_PARTY_NOTICES.md).\n")
        out.write(" * Key: `<phosphor-name>:<weight>`. Value: SVG path data (viewport 256x256), paths joined by `|`.\n */\n")
        out.write("internal object PhosphorData {\n    val paths: Map<String, String> = mapOf(\n")
        for key in sorted(data):
            out.write(f"        {kotlin_string(key)} to {kotlin_string(data[key])},\n")
        out.write("    )\n}\n")

    with open(base / "symbol/SymbolNameMap.kt", "w") as out:
        out.write(HEADER + "\n")
        out.write("package top.yukonga.miuix.kmp.apple.symbol\n\n")
        out.write("/**\n * SF Symbols base name -> Phosphor icon name, used by [PhosphorSymbolProvider].\n")
        out.write(" * Generated from tools/generate_phosphor.py. A `.fill` suffix on an SF Symbols name\n")
        out.write(" * selects Phosphor's fill weight, so only base names are listed.\n */\n")
        out.write("internal val SfToPhosphorNames: Map<String, String> = mapOf(\n")
        for sf, ph in kept:
            out.write(f"    {kotlin_string(sf)} to {kotlin_string(ph)},\n")
        out.write(")\n")

    print(f"mapped {len(kept)} SF names -> {len({p for _, p in kept})} Phosphor icons, {len(data)} variants")
    if missing:
        print("missing in Phosphor (skipped):")
        for m in missing:
            print("  ", m)
    return 0


if __name__ == "__main__":
    sys.exit(main())

# Javions

Javions is a Java 17 / JavaFX application that demodulates and decodes ADS‑B traffic captured with an AirSpy SDR, then visualises every tracked aircraft on top of OpenStreetMap tiles. The project was built as part of the EPFL CS‑108 “Pratique de la programmation” course by Mateo Thonet and Lancelot Charvillat and is now ready to be shared on GitHub.

## Features

- **AirSpy demodulation pipeline** – see `ch.epfl.javions.demodulation` for the power computation window, samples decoder, and ADS‑B demodulator able to consume the raw I/Q stream.
- **ADS‑B decoding** – `RawMessage`, `MessageParser`, and the CPR decoder recover callsigns, positions, speeds, and aircraft metadata.
- **Aircraft database integration** – metadata is loaded from `resources/aircraft.zip` and joined with message content to enrich what is shown on screen.
- **Interactive map** – the GUI (JavaFX) renders aircraft icons, trajectories, and the status line on top of map tiles fetched via `TileManager`, with data cached locally in `tile-cache/`.
- **Table driven workflow** – users can select aircraft from the table, double‑click to center the map, and track state changes in real time.  

## Repository layout

| Path | Description |
| --- | --- |
| `src/ch/epfl/javions` | Main sources: demodulation, ADS‑B decoding, utilities, and the JavaFX GUI controllers. |
| `resources/` | CSS themes, the `aircraft.zip` database, and a couple of sample message captures (`messages_*.bin`) plus `samples.bin` for SDR testing. |
| `tile-cache/` | On‑disk cache for OpenStreetMap tiles. Leave the folder writeable so additional tiles can be downloaded when panning. |
| `test/` | JUnit 5 tests supplied with the course. Run them from your IDE or with any JUnit 5 runner. |
| `out/` | Default IntelliJ build output folder. The commands below also use `out/production` for compiled classes. |

## Requirements

- Java 17 (the project targets `JDK_17_PREVIEW` in IntelliJ; any modern JDK 17 works).
- JavaFX 17+ SDK (downloadable from [Gluon](https://gluonhq.com/products/javafx/)); set `PATH_TO_FX` to the `lib` directory of that SDK.
- (Optional) AirSpy (R2/Mini) SDR if you want to feed the live I/Q stream through stdin.
- About 500 MB disk space for map tiles and recorded captures.

## Getting started

```bash
git clone https://github.com/<your-username>/Javions.git
cd Javions
export PATH_TO_FX=/path/to/javafx-sdk-21/lib   # adapt to your installation
```

Compile the sources and copy the runtime resources next to the compiled classes:

```bash
mkdir -p out/production
javac --release 17 \
      --module-path "$PATH_TO_FX" \
      --add-modules javafx.controls,javafx.graphics \
      -d out/production \
      $(find src -name "*.java")
cp -R resources/* out/production/
```

> On Windows PowerShell, replace the last line of the `javac` command with `Get-ChildItem -Recurse -Filter *.java src | % FullName` or simply build from IntelliJ.

## Running the application

### Replay a recorded session

Two decoded recordings are versioned under `resources/messages_*.bin`. Pass one of those files as the only argument and the player will respect the timestamps to replay the session in real time.

```bash
java --module-path "$PATH_TO_FX" \
     --add-modules javafx.controls,javafx.graphics \
     -cp out/production \
     ch.epfl.javions.gui.Main resources/messages_20230520_1725.bin
```

Controls:
- Drag the map to pan, use the mouse wheel or trackpad to zoom.
- Click an aircraft icon or row to select it; double‑click a row to center the map on that aircraft.
- Watch the status line for the number of tracked aircraft and total decoded messages.

### Demodulate from raw AirSpy samples

When no argument is provided, `Main` expects the AirSpy binary stream (12‑bit unsigned samples packed on 16 bits, the default `airspy_rx` format) on `STDIN`. You can test with the short `resources/samples.bin` file or feed live samples straight from the radio:

```bash
# Small demo with the bundled sample batch
java --module-path "$PATH_TO_FX" \
     --add-modules javafx.controls,javafx.graphics \
     -cp out/production \
     ch.epfl.javions.gui.Main < resources/samples.bin

# Example live command (adjust gain/frequency/sample rate to match your device)
airspy_rx -f 1090000000 -w - | \
java --module-path "$PATH_TO_FX" \
     --add-modules javafx.controls,javafx.graphics \
     -cp out/production \
     ch.epfl.javions.gui.Main
```

The demodulator continuously fills the `tile-cache/` directory with OSM tiles; avoid deleting it during a run and please respect the OpenStreetMap tile usage policy when sharing binaries of this project.

## Running the tests

All unit tests live under `test/` and use JUnit 5. You can:

1. Open the project in IntelliJ IDEA (the `.iml` file is already provided) and run the test suites directly from the IDE, or
2. Download the [JUnit Platform Console Standalone](https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/) jar and run
   ```bash
   java -jar junit-platform-console-standalone-1.10.1.jar \
        --class-path out/production:src:test \
        --scan-class-path
   ```
   after compiling both `src` and `test`.

## Data & attribution

- Aircraft metadata originates from the OpenSky Network dataset, redistributed here as `resources/aircraft.zip`.
- Basemap tiles are served by `tile.openstreetmap.org`. The cache is pre-populated for a few zoom levels and grows on demand.
- Sample captures were collected over the Lausanne region during 2023 and are provided strictly for educational use.


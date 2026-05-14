const DEFAULT_CLUSTER_COUNT = "2";
const NEXT_SONG_OUTPUT = "output/nextsong.csv";

const paPresets = {
    "": {
        input: "database/files/file1.csv",
        output: "output/web_pa1.csv",
        extra: ""
    },
    "-a": {
        input: "database/files/file2.csv",
        output: "output/web_pa2.csv",
        extra: ""
    },
    "-u": {
        input: "database/files/file2.csv",
        output: "output/web_pa3.csv",
        extra: ""
    },
    "-p": {
        input: "database/files/file4.csv",
        output: "output/web_pa4.csv",
        extra: ""
    },
    "-r": {
        input: "database/files/file3.csv",
        output: "output/web_pa5.csv",
        extra: "song3,song5,song6"
    },
    "-s": {
        input: "database/files/rockpop.csv",
        output: "output/web_pa6_playlist.csv",
        extra: "2,Bohemian Rhapsody,Stairway to Heaven"
    }
};

async function postForm(url, data) {
    setOutput("Running...");

    try {
        const response = await fetch(url, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams(data)
        });

        const text = await response.text();
        setOutput(text);
    } catch (error) {
        setOutput("Error: " + error.message);
    }
}

function generatePlaylist() {
    postForm("/api/playlist", {
        inputFile: valueOf("playlistInput"),
        outputFile: outputPath(valueOf("playlistOutput"), ".csv"),
        clusters: DEFAULT_CLUSTER_COUNT,
        seeds: valueOf("seeds")
    });
}

function playNextSong() {
    postForm("/api/next", {
        playlistFile: outputPath(valueOf("nextPlaylist"), ".csv"),
        outputFile: NEXT_SONG_OUTPUT,
        historyFile: outputPath(valueOf("historyFile"), ".txt")
    });
}

function clearHistory() {
    postForm("/api/clear-history", {
        historyFile: outputPath(valueOf("historyFile"), ".txt")
    });
}

function lookUpLyrics() {
    postForm("/api/lyrics", {
        inputFile: valueOf("lyricsInput"),
        outputFile: outputPath(valueOf("lyricsOutput"), ".txt"),
        song: valueOf("song"),
        artist: valueOf("artist")
    });
}

function runPaMode() {
    postForm("/api/pa", {
        inputFile: valueOf("paInput"),
        outputFile: valueOf("paOutput"),
        mode: valueOf("paMode"),
        extraArgs: valueOf("paExtra")
    });
}

function applyPaPreset() {
    const mode = valueOf("paMode");
    const preset = paPresets[mode];

    if (!preset) {
        return;
    }

    document.getElementById("paInput").value = preset.input;
    document.getElementById("paOutput").value = preset.output;
    document.getElementById("paExtra").value = preset.extra;
}

function outputPath(baseName, extension) {
    let cleanName = baseName.trim();

    if (cleanName.length === 0) {
        cleanName = "untitled";
    }

    cleanName = cleanName.replace(/^output[\\/]/, "");
    cleanName = cleanName.replace(/[\\/]/g, "_");

    if (cleanName.endsWith(extension)) {
        return "output/" + cleanName;
    }

    return "output/" + cleanName + extension;
}

function valueOf(id) {
    return document.getElementById(id).value;
}

function setOutput(text) {
    document.getElementById("output").textContent = text;
}

function clearOutput() {
    setOutput("Output will appear here.");
}
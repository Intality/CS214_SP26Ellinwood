# Final Project

This final project builds on the PA music recommendation system from the semester. The original PA6 project generated a playlist of recommended songs using rating data, prediction logic, normalization, and K-means clustering. For the final project, I expanded that system into something closer to a real music application.

The final version now includes next-song playback, playback history, lyrics lookup, and a browser-based dashboard. The original command-line features still work, but the new interface makes the project much easier to use and demonstrate.

# Motivation

The goal of this project was to extend the PA6 recommendation system into something that feels closer to how a real music app works. PA6 could generate a recommended playlist, but when someone listens to a service like Pandora, the recommendation system may be building a playlist behind the scenes while the user only sees the next song that actually plays. I wanted to replicate that idea by taking a generated playlist and adding a next-song playback feature.

I also wanted the program to remember what already played. If the system keeps choosing from the full playlist every time, it can repeat songs too quickly. Adding playback history made the next-song feature more realistic because the program can skip songs that have already played until the playlist is exhausted.

The lyrics feature came from a different part of music listening. As a 1990s kid, if you wanted to know the lyrics to a song, you usually had to buy the album and read the lyric booklet, or you had to guess what the singer was saying. That still matters with recommended music because a user may hear a new song and want to know the lyrics. I also liked the idea because misheard lyrics are common. For example, I used to think the song Blink-182 What's My Age Again? lyrics were “I walk alone, to get the feeling right” but it was actually “I wore cologne to get the feeling right.” The lyrics lookup feature gives the user a way to move from a recommended song to the actual words.

The browser dashboard was added to make the project easier to use. The command-line modes still work, but the web interface gives the user labeled fields, buttons, and visible output instead of requiring long Gradle commands.

# Tasks

## Feature 1: Fisher–Yates Next Song Selection

The first new feature is a next-song generator using the Fisher–Yates shuffle algorithm.

PA6 already creates the recommended playlist. This feature takes that playlist and decides which song should actually play next. Instead of leaving the user with only a list of recommendations, the program now has a playback step that selects one song from the playlist and writes it to file.

I used Fisher–Yates because it is designed to fairly shuffle a list. A normal sort would create a predictable order, which does not make sense for music playback. A single random index could pick one song, but it does not really model a shuffled playlist. Fisher–Yates lets the program shuffle the available songs first, then choose the next song from that shuffled order.

I also added playback history. After a song is selected, the program records it in a history file. The next time the feature runs, it checks that history and skips songs that have already been played. Once every song in the playlist has been played, the program writes a message saying that all songs have already been played. That message is written to the output file and is also displayed in the web dashboard.

Supported flags:

```bash
-n
-next
```

Example without playback history:

```bash
gradle run -q --args="'output/generated_playlist.csv' 'output/nextsong.csv' '-next'"
cat output/nextsong.csv
```

Example with playback history:

```bash
gradle run -q --args="'output/generated_playlist.csv' 'output/nextsong.csv' '-next' 'output/playback_history.txt'"
cat output/nextsong.csv
cat output/playback_history.txt
```

Example output when a song is selected:

```text
The next song to be played is:

Hotel California
```

Once all songs have already been played, the following message appears in the output file. The web dashboard also displays the playback history below the message:

```text
All songs in this playlist have already been played.
```

## Feature 2: Lyrics Lookup API

The second new feature is a lyrics lookup system using an external API.

The program takes a song title, checks that the song exists in the input dataset, finds the matching artist, calls the lyrics API, and writes the lyrics to a text file. This adds another useful step after recommendations because the user can go from a song in the system to more information about that song.

The lyrics feature uses a dataset with artist information:

```text
song,artist,user,rating
```

The original PA files used this format:

```text
song,user,rating
```

The artist field matters because the lyrics API needs both the song title and the artist name. It also helps with songs that share the same title.

Supported flags:

```bash
-y
-lyrics
```

Example:

```bash
gradle run -q --args="'database/files/big_music_with_artists.csv' 'output/lyrics.txt' '-lyrics' 'Bohemian Rhapsody'"
cat output/lyrics.txt
```

Short flag version:

```bash
gradle run -q --args="'database/files/big_music_with_artists.csv' 'output/lyrics.txt' '-y' 'Bohemian Rhapsody'"
cat output/lyrics.txt
```

Example output:

```text
Song: Bohemian Rhapsody
Artist: Queen

<lyrics output>
```

### Lyrics lookup with duplicate song titles

If multiple artists have the same song title, the program does not guess. It writes a message asking the user to specify the artist.

```bash
gradle run -q --args="'database/files/big_music_with_artists.csv' 'output/lyrics.txt' '-lyrics' 'Hurt'"
cat output/lyrics.txt
```

Expected output:

```text
Error: multiple artists found for 'Hurt'. Please specify artist.
- Johnny Cash
- Nine Inch Nails
```

Then the user can run the command again with the artist included:

```bash
gradle run -q --args="'database/files/big_music_with_artists.csv' 'output/lyrics.txt' '-lyrics' 'Hurt' 'Johnny Cash'"
cat output/lyrics.txt
```

Expected output:

```text
Song: Hurt
Artist: Johnny Cash

<lyrics output>
```

## Feature 3: Browser-Based Music Dashboard

The third new feature is a browser-based dashboard for the project.

This feature starts a local Java web server and lets the user interact with the project through a web page. The dashboard can generate a playlist, play the next song, clear playback history, look up lyrics, run earlier PA tools, and show the output in the browser.

This was important because the project became much easier to use once the commands were moved behind a simple interface. Instead of typing a long Gradle command, the user can enter a playlist name, seed songs, lyrics information, or playback history name into a form and click a button.

The dashboard connects to the same Java logic as the command-line version, so it is not a separate mockup. It is another way to use the existing project features.

# How to Compile and Run

## Compile and test

```bash
gradle clean build
```

## Run the browser dashboard

The browser dashboard is the easiest way to use the final project features.

```bash
gradle runweb
```

Then open this address in a browser:

```text
http://localhost:8080
```

The dashboard lets the user generate a playlist, play the next song, clear playback history, look up lyrics, run earlier PA music analysis tools, and view program output from the browser.

If port `8080` is already in use, check what is using it:

```bash
lsof -i :8080
```

Then stop the old process:

```bash
kill -9 <PID>
```

## Run original PA modes

### PA1 song statistics

```bash
gradle run -q --args="'database/files/file1.csv' 'pa1out.csv'"
```

### PA2 user analysis

```bash
gradle run -q --args="'database/files/file2.csv' 'pa2out.csv' '-a'"
```

or:

```bash
gradle run -q --args="'database/files/file2.csv' 'pa2out.csv' '-analysis'"
```

### PA3 song similarity

```bash
gradle run -q --args="'database/files/file2.csv' 'pa3out.csv' '-u'"
```

or:

```bash
gradle run -q --args="'database/files/file2.csv' 'pa3out.csv' '-similarity'"
```

### PA4 predictions

```bash
gradle run -q --args="'database/files/file4.csv' 'pa4out.csv' '-p'"
```

or:

```bash
gradle run -q --args="'database/files/file4.csv' 'pa4out.csv' '-predict'"
```

### PA5 recommendations

```bash
gradle run -q --args="'database/files/file3.csv' 'pa5out.csv' '-r' 'song3' 'song5' 'song6'"
```

or:

```bash
gradle run -q --args="'database/files/file3.csv' 'pa5out.csv' '-recommend' 'song3' 'song5' 'song6'"
```

### PA6 playlist generation

```bash
gradle run -q --args="'database/files/rockpop.csv' 'output/generated_playlist.csv' '-s' '2' 'Bohemian Rhapsody' 'Stairway to Heaven'"
```

or:

```bash
gradle run -q --args="'database/files/rockpop.csv' 'output/generated_playlist.csv' '-playlist' '2' 'Bohemian Rhapsody' 'Stairway to Heaven'"
```

## Run new final project features from the command line

The browser dashboard is recommended, but the new features can also be run from the command line.

## Feature One: Next song with playback history

This feature uses a playlist generated by PA6, selects the next song with Fisher-Yates shuffle, and then tracks playback history so songs are not repeated until the playlist is exhausted.

### Step 1: Generate a playlist

This creates the playlist that the next-song feature will use.

```bash
gradle run -q --args="'database/files/rockpop.csv' 'output/generated_playlist.csv' '-playlist' '2' 'Bohemian Rhapsody' 'Stairway to Heaven'"
cat output/generated_playlist.csv
```

Expected output format:

```text
Stairway to Heaven
Hotel California
November Rain
Sweet Child O' Mine
```

The exact songs may change depending on the dataset and clustering result.

### Step 2: Play the next song

This reads the generated playlist and writes the selected song to `output/nextsong.csv`.

```bash
gradle run -q --args="'output/generated_playlist.csv' 'output/nextsong.csv' '-next'"
cat output/nextsong.csv
```

Short flag version:

```bash
gradle run -q --args="'output/generated_playlist.csv' 'output/nextsong.csv' '-n'"
cat output/nextsong.csv
```

Expected output format:

```text
The next song to be played is:

Hotel California
```

Note: Fisher-Yates may select a different song than the example above. As long as the result is a song from the generated playlist, the result is valid.

### Step 3: Play the next song with playback history

This version also writes the selected song to a history file. On later runs, songs already listed in the history file are skipped until the playlist is exhausted.

```bash
gradle run -q --args="'output/generated_playlist.csv' 'output/nextsong.csv' '-next' 'output/playback_history.txt'"
cat output/nextsong.csv
cat output/playback_history.txt
```

Expected `output/nextsong.csv` output:

```text
The next song to be played is:

Hotel California
```

Expected `output/playback_history.txt` output:

```text
Hotel California
```

After all songs have been played, `output/nextsong.csv` displays:

```text
All songs in this playlist have already been played.
```

## Feature Two: Lyrics lookup

This feature uses the artist-aware lyrics dataset, finds the matching artist for the requested song, calls the lyrics API, and writes the result to a text file.

```bash
gradle run -q --args="'database/files/big_music_with_artists.csv' 'output/lyrics.txt' '-lyrics' 'Bohemian Rhapsody'"
cat output/lyrics.txt
```

Short flag version:

```bash
gradle run -q --args="'database/files/big_music_with_artists.csv' 'output/lyrics.txt' '-y' 'Bohemian Rhapsody'"
cat output/lyrics.txt
```

Expected output format:

```text
Song: Bohemian Rhapsody
Artist: Queen

<lyrics output>
```

### Lyrics lookup with duplicate song titles

If multiple artists have the same song title, the program does not guess. It writes a message asking the user to specify the artist.

```bash
gradle run -q --args="'database/files/big_music_with_artists.csv' 'output/lyrics.txt' '-lyrics' 'Hurt'"
cat output/lyrics.txt
```

Expected output:

```text
Error: multiple artists found for 'Hurt'. Please specify artist.
- Johnny Cash
- Nine Inch Nails
```

Then the user can run the command again with the artist included:

```bash
gradle run -q --args="'database/files/big_music_with_artists.csv' 'output/lyrics.txt' '-lyrics' 'Hurt' 'Johnny Cash'"
cat output/lyrics.txt
```

Expected output format:

```text
Song: Hurt
Artist: Johnny Cash

<lyrics output>
```

# Retrospective

### What went well?

Overall, this project came together smoothly because the PA6 recommendation pipeline was already stable. I was able to build on the existing playlist generation instead of starting over, which made the new features feel connected to the original project.

The next-song feature was a natural extension of PA6. Fisher-Yates was a good fit because the goal was to shuffle a playlist and select what should play next, not sort the songs or repeatedly pick from the full list. Adding playback history made the feature stronger because it prevents repeats until the playlist has been exhausted.

The lyrics lookup feature also worked well because it added a different kind of music interaction. After generating or selecting a song, the user can look up the lyrics and save them to a file. Updating the dataset to include artists helped make that feature more accurate, especially for songs with duplicate titles.

The browser dashboard was the biggest usability improvement. The command-line version still works, but the web interface makes the project much easier to demonstrate and use. Instead of typing long Gradle commands, the user can enter values into fields, click buttons, and see the output in the browser.

### What could be improved?

One thing that could be improved is how the web dashboard handles input files. Right now, the user types file paths into text fields, which works, but it still assumes the user knows where the files are located and how the project folders are organized.

A future version could let the user choose or upload a CSV file directly from the browser. The program could then validate the uploaded file, check edge cases, run the selected PA or final project feature, and either display the result on the page or provide the output file for download.

This was one of the parts I was not fully sure how to implement because a real file-upload workflow would require the browser, the Java web server, and the file-processing code to work together differently than the current text-field approach. It would be a worthwhile improvement because it would make the dashboard easier to use and reduce file path or file format errors before the program runs.
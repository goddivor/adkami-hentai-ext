# Adkami Extension for Aniyomi

<p align="center">
  <img src="res/mipmap-xxxhdpi/ic_launcher.png" alt="Adkami Logo" width="120">
</p>

<p align="center">
  <strong>French hentai streaming extension for Aniyomi</strong>
</p>

---

## 📖 About

This is an **Aniyomi extension** that provides access to [Adkami](https://hentai.adkami.com), a French hentai streaming website. Watch your favorite hentai in VF (French dub), VOSTFR (French subtitles), or VOSTA (English subtitles) directly within the Aniyomi app.

### Features

- ✅ **Browse & Search** - Discover hentai titles
- ✅ **Advanced Filters** - Filter by genre, rating, status, quality, and more
- ✅ **Multiple Video Servers** - Support for 7 different video players (Vidmoly, Voe, StreamTape, Dood, Sibnet, VK, Sendvid)
- ✅ **VF, VOSTFR & VOSTA** - Choose between French dubbed, French subtitled, or English subtitled versions
- ✅ **Multi-Season Support** - Navigate through multiple seasons easily
- ✅ **Deep Link Support** - Open anime directly from browser links
- ✅ **Customizable Thumbnails** - Choose between banner or cover images
- ✅ **Preferred Player** - Set your favorite video player for automatic sorting
- ✅ **Quality Filters** - Filter by uncensored (NC) or Blu-ray (BD) quality

---

## 📸 Screenshots

<div align="center">

### Extension in Sources List
<img src="screenshots/adkami-ext-module.png" alt="Extension Module" width="200">

### Browse Anime
<img src="screenshots/adkami-main-page.png" alt="Main Page" width="200">

### Advanced Filtering
<img src="screenshots/adkami-filter-feature.png" alt="Filter Feature" width="200">

### Advanced Settings
<img src="screenshots/adkami-settings.png" alt="Settings Page" width="200">

### Anime Gallery
<img src="screenshots/adkami-in-gallery.png" alt="Gallery View" width="200">

### Anime Details & Episodes
<img src="screenshots/adkami-anime-page.png" alt="Anime Page" width="200">

### Video Playback
<img src="screenshots/adkami-anime-play.jpeg" alt="Video Player" width="400">

</div>

---

## 🚀 Installation

### Prerequisites

- **[Aniyomi](https://github.com/aniyomiorg/aniyomi)** app installed on your Android device
- Android 6.0 (API 23) or higher

### Installation Steps

1. Download the latest `.apk` file from the [Releases](../../releases) page
2. Open **Aniyomi** app
3. Go to **Browse** → **Extensions**
4. Tap the **Install** button (📦 icon) in the top right
5. Select the downloaded `.apk` file
6. Grant necessary permissions if prompted
7. The extension will appear in your **Sources** list

---

## 🎯 Usage

### Browsing Anime

1. Open Aniyomi and go to **Browse** → **Sources**
2. Select **Adkami** (marked with 🇫🇷 Français 18+)
3. Browse **Popular** or **Latest** anime
4. Use the **Filter** button to refine your search

### Search Filters

The extension provides comprehensive search filters:

- **Genres**: Action, Romance, Hentai, Vanilla, NTR, Ecchi, Yuri, Yaoi, and 40+ more
- **Rating**: Filter by score (1-10)
- **Status**: Ongoing, Completed, Abandoned
- **Sort By**: Alphabetical, Rating, Voters, Popularity
- **Episode Count**: Few (1-13), Normal (14-26), Many (27+)
- **Quality**: Uncensored (NC), Blu-ray (BD)

### Deep Link Support

You can open anime directly from your browser:
1. Visit any anime page on adkami.com
2. The link will automatically open in Aniyomi
3. The anime will be loaded directly in the app

---

## ⚙️ Configuration

Access settings via **Extension Settings** in Aniyomi.

### Thumbnail Type

Choose the image format for anime thumbnails:

- **Banner** (grande image) - Default, larger images
- **Cover** (petite image) - Smaller, compact images

### Preferred Player

Choose your favorite video player. Videos from this player will appear first in the list:

- **Vidmoly** - Default
- **Voe**
- **StreamTape**
- **Dood**
- **Sibnet**
- **VK**
- **Sendvid**

---

## 🎬 Supported Video Players

The extension automatically extracts videos from multiple sources:

| Player | Host | Notes |
|--------|------|-------|
| **Vidmoly** | vidmoly.net | Multiple qualities |
| **Voe** | voe.sx | Multiple qualities |
| **StreamTape** | streamtape.com | Single quality |
| **Dood** | dood.stream | Multiple qualities |
| **Sibnet** | sibnet.ru | Single quality |
| **VK** | vk.com | Multiple qualities |
| **Sendvid** | sendvid.com | Single quality |

The app will display all available video sources for each episode. Choose the one that works best for you.

---

## 🛠️ Technical Details

### Built With

- **Language**: Kotlin
- **Min SDK**: Android 6.0 (API 23)
- **Framework**: Aniyomi Extension API
- **Architecture**: ParsedAnimeHttpSource

### Dependencies

This extension uses external video extractor libraries:
- `vidmoly-extractor` - Vidmoly player support
- `voe-extractor` - Voe player support
- `streamtape-extractor` - StreamTape player support
- `dood-extractor` - Dood player support
- `sibnet-extractor` - Sibnet player support
- `vk-extractor` - VK player support
- `sendvid-extractor` - Sendvid player support

---

## 🐛 Troubleshooting

### No videos appear
- Try a different video server/player
- Check your internet connection
- Some servers may be temporarily down

### Extension not showing in sources
- Make sure you installed the correct `.apk` file
- Restart the Aniyomi app
- Check that the extension is enabled in settings

### Videos won't play
- Some video hosts may be blocked in your region
- Try using a VPN if necessary
- Switch to a different video server

---

## 📝 License

This extension is provided as-is for personal use. Please respect the original content creators and copyright holders.

---

## ⚠️ Disclaimer

This extension is not affiliated with or endorsed by Adkami or Aniyomi. It is a third-party extension created for educational purposes. Users are responsible for complying with their local laws regarding streaming content.

---

## 🤝 Contributing

Contributions are welcome! Feel free to:
- Report bugs
- Suggest new features
- Submit pull requests
- Improve documentation

---

<p align="center">
  Made with ❤️ for the anime community
</p>

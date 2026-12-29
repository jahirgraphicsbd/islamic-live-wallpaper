
// =====================================
// ISLAMIC LIVE CLOCK
// =====================================

// Language
let currentLanguage = localStorage.getItem("language") || "bn";

// Prayer data
let todayPrayerTimes = null;
let tomorrowPrayerTimes = null;
let loadedDate = "";

// Hijri date data
let hijriDateData = null;


// =====================================
// PRAYER NAMES
// =====================================

const prayerNames = {
    bn: {
        Fajr: "ফজর",
        Sunrise: "সূর্যোদয়",
        Dhuhr: "যোহর",
        Asr: "আসর",
        Maghrib: "মাগরিব",
        Isha: "ইশা"
    },

    en: {
        Fajr: "Fajr",
        Sunrise: "Sunrise",
        Dhuhr: "Dhuhr",
        Asr: "Asr",
        Maghrib: "Maghrib",
        Isha: "Isha"
    }
};


// =====================================
// HIJRI MONTH NAMES
// =====================================

const hijriMonths = {
    "muharram": "মুহাররম",
    "safar": "সফর",
    "rabi' al-awwal": "রবিউল আউয়াল",
    "rabi al-awwal": "রবিউল আউয়াল",
    "rabi' al-thani": "রবিউস সানি",
    "rabi al-thani": "রবিউস সানি",
    "jumada al-awwal": "জমাদিউল আউয়াল",
    "jumada al-akhira": "জমাদিউস সানি",
    "jumada al-akhirah": "জমাদিউস সানি",
    "rajab": "রজব",
    "sha'ban": "শাবান",
    "shaban": "শাবান",
    "ramadan": "রমজান",
    "shawwal": "শাওয়াল",
    "dhu al-qadah": "জিলকদ",
    "dhu al-hijjah": "জিলহজ"
};


// =====================================
// DATE FUNCTIONS
// =====================================

function getDateString(date) {

    const day = String(date.getDate()).padStart(2, "0");
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const year = date.getFullYear();

    return `${day}-${month}-${year}`;
}


// =====================================
// BANGLA CALENDAR DATE
// =====================================

function getBanglaDate(date) {

    const months = [
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়",
        "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ",
        "মাঘ", "ফাল্গুন", "চৈত্র"
    ];

    const year = date.getFullYear();
    const month = date.getMonth();

    const start = new Date(year, 3, 14);

    const banglaYear = year - 593;

    let days = Math.floor(
        (new Date(year, month, date.getDate()) - start) / 86400000
    );

    let currentYear = banglaYear;

    if (days < 0) {
        currentYear--;
        days += 365;
    }

    const lengths = [31,31,31,31,31,31,30,30,30,30,29,30];

    const leap = new Date(year, 1, 29).getMonth() === 1;

    if (leap) {
        lengths[10] = 30;
    }

    let banglaMonth = 0;

    while (
        banglaMonth < 11 &&
        days >= lengths[banglaMonth]
    ) {
        days -= lengths[banglaMonth];
        banglaMonth++;
    }

    const bn = number => number.toLocaleString("bn-BD");

    return `${bn(days + 1)} ${months[banglaMonth]} ${bn(currentYear)} বঙ্গাব্দ`;
}


// =====================================
// HIJRI DATE FROM ALADHAN API
// =====================================

function formatHijriDate() {

    if (!hijriDateData) {

        return currentLanguage === "bn"
            ? "হিজরি তারিখ লোড হচ্ছে..."
            : "Loading Hijri date...";

    }

    const day = Number(hijriDateData.day);
    const year = Number(hijriDateData.year);

    const monthEnglish = hijriDateData.month.en;

    const monthBangla =
        hijriMonths[monthEnglish.toLowerCase()] || monthEnglish;

    if (currentLanguage === "bn") {

        const bn = number =>
            number.toLocaleString("bn-BD");

        return `${bn(day)} ${monthBangla} ${bn(year)} হিজরি`;

    }

    return `${day} ${monthEnglish} ${year} AH`;
}


// =====================================
// LOAD HIJRI DATE
// =====================================

async function loadHijriDate() {

    try {

        const today = new Date();

        const apiDate = getDateString(today);

        const url =
            `https://api.aladhan.com/v1/timingsByCity/${apiDate}` +
            `?city=Shariatpur&country=Bangladesh&method=1&school=1`;

        const response = await fetch(url);

        if (!response.ok) {
            throw new Error("Hijri API request failed");
        }

        const result = await response.json();

        if (result.code !== 200) {
            throw new Error("Hijri date unavailable");
        }

        hijriDateData = result.data.date.hijri;

        document.getElementById("hijriDate").innerText =
            formatHijriDate();

    } catch (error) {

        console.error("Hijri Date Error:", error);

        document.getElementById("hijriDate").innerText =
            currentLanguage === "bn"
                ? "হিজরি তারিখ পাওয়া যায়নি"
                : "Hijri date unavailable";

    }
}


// =====================================
// CLOCK AND DATE
// =====================================

function updateClock() {

    const now = new Date();

    const locale =
        currentLanguage === "bn" ? "bn-BD" : "en-GB";

    // Time
    const time = now.toLocaleTimeString(locale, {
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit",
        hour12: true
    });

    // English / Bangla date
    const date = now.toLocaleDateString(locale, {
        weekday: "long",
        year: "numeric",
        month: "long",
        day: "numeric"
    });

    // Bangla calendar date
    const banglaDate = getBanglaDate(now);

    document.getElementById("clock").innerText = time;

    document.getElementById("date").innerText = date;

    document.getElementById("banglaDate").innerText =
        banglaDate;

    document.getElementById("hijriDate").innerText =
        formatHijriDate();

    document.getElementById("languageBtn").innerText =
        currentLanguage === "bn" ? "English" : "বাংলা";
}


// =====================================
// LANGUAGE CHANGE
// =====================================

function toggleLanguage() {

    currentLanguage =
        currentLanguage === "bn" ? "en" : "bn";

    localStorage.setItem("language", currentLanguage);

    updateClock();

    if (todayPrayerTimes) {
        displayPrayerTimes();
    }

    updateCountdown();

    loadWeather();
}


// =====================================
// PRAYER TIME API
// =====================================

async function getPrayerData(date) {

    const apiDate = getDateString(date);

    const url =
        `https://api.aladhan.com/v1/timingsByCity/${apiDate}` +
        `?city=Shariatpur&country=Bangladesh&method=1&school=1`;

    const response = await fetch(url);

    if (!response.ok) {
        throw new Error("Prayer API request failed");
    }

    const result = await response.json();

    if (result.code !== 200) {
        throw new Error("Prayer time data unavailable");
    }

    return result.data.timings;
}


// =====================================
// LOAD PRAYER TIMES
// =====================================

async function loadPrayerTimes() {

    try {

        document.getElementById("prayerTimes").innerText =
            currentLanguage === "bn"
                ? "নামাজের সময় লোড হচ্ছে..."
                : "Loading prayer times...";

        const today = new Date();

        const tomorrow = new Date(today);

        tomorrow.setDate(tomorrow.getDate() + 1);

        const [todayData, tomorrowData] =
            await Promise.all([
                getPrayerData(today),
                getPrayerData(tomorrow)
            ]);

        todayPrayerTimes = todayData;

        tomorrowPrayerTimes = tomorrowData;

        loadedDate = getDateString(today);

        displayPrayerTimes();

        updateCountdown();

    } catch (error) {

        console.error("Prayer API Error:", error);

        document.getElementById("prayerTimes").innerText =
            currentLanguage === "bn"
                ? "নামাজের সময় লোড করা যায়নি। ইন্টারনেট পরীক্ষা করুন।"
                : "Could not load prayer times. Check internet.";

    }
}


// =====================================
// FORMAT PRAYER TIME
// =====================================

function formatPrayerTime(time) {

    const match = time.match(/\d{1,2}:\d{2}/);

    if (!match) return time;

    const [hour, minute] =
        match[0].split(":").map(Number);

    const date = new Date();

    date.setHours(hour, minute, 0, 0);

    return date.toLocaleTimeString(
        currentLanguage === "bn" ? "bn-BD" : "en-GB",
        {
            hour: "2-digit",
            minute: "2-digit",
            hour12: true
        }
    );
}


// =====================================
// GOLD LINE ICONS
// =====================================

const prayerIcons = {

    Fajr: `
        <svg viewBox="0 0 24 24" class="gold-icon">
            <path d="M3 18h18M5 18a7 7 0 0 1 14 0M12 2v4M5 7l2 2M19 7l-2 2"/>
        </svg>
    `,

    Sunrise: `
        <svg viewBox="0 0 24 24" class="gold-icon">
            <path d="M3 18h18M5 18a7 7 0 0 1 14 0M12 2v4M5 7l2 2M19 7l-2 2"/>
        </svg>
    `,

    Dhuhr: `
        <svg viewBox="0 0 24 24" class="gold-icon">
            <circle cx="12" cy="12" r="5"/>
            <path d="M12 1v2M12 21v2M1 12h2M21 12h2M4.2 4.2l1.4 1.4M18.4 18.4l1.4 1.4M4.2 19.8l1.4-1.4M18.4 5.6l1.4-1.4"/>
        </svg>
    `,

    Asr: `
        <svg viewBox="0 0 24 24" class="gold-icon">
            <path d="M3 18h18M5 18a7 7 0 0 1 14 0M12 3v4M5 8l2 2M19 8l-2 2"/>
        </svg>
    `,

    Maghrib: `
        <svg viewBox="0 0 24 24" class="gold-icon">
            <path d="M3 18h18M5 18a7 7 0 0 1 14 0M12 4v3M5 9l2 2M19 9l-2 2"/>
        </svg>
    `,

    Isha: `
        <svg viewBox="0 0 24 24" class="gold-icon">
            <path d="M20 15.5A8 8 0 0 1 8.5 4 8 8 0 1 0 20 15.5Z"/>
            <path d="M17 3v3M15.5 4.5h3"/>
        </svg>
    `
};


// =====================================
// DISPLAY PRAYER TIMES
// =====================================

function displayPrayerTimes() {

    if (!todayPrayerTimes) return;

    const names = prayerNames[currentLanguage];

    const prayers = [
        "Fajr",
        "Sunrise",
        "Dhuhr",
        "Asr",
        "Maghrib",
        "Isha"
    ];

    const html = prayers.map(prayer => `

        <div class="prayer-item">

            <div class="prayer-icon">
                ${prayerIcons[prayer]}
            </div>

            <div class="prayer-details">

                <span>${names[prayer]}</span>

                <span>
                    ${formatPrayerTime(todayPrayerTimes[prayer])}
                </span>

            </div>

        </div>

    `).join("");

    document.getElementById("prayerTimes").innerHTML = html;

    displaySehriIftar();
}


// =====================================
// SEHRI AND IFTAR TIMES
// =====================================

function displaySehriIftar() {

    if (!todayPrayerTimes) return;

    const sehriTime =
        formatPrayerTime(todayPrayerTimes.Fajr);

    const iftarTime =
        formatPrayerTime(todayPrayerTimes.Maghrib);

    const isBangla = currentLanguage === "bn";

    document.getElementById("sehriTitle").innerText =
        isBangla ? "সেহরির শেষ সময়" : "Sehri Ends";

    document.getElementById("iftarTitle").innerText =
        isBangla ? "ইফতারের সময়" : "Iftar Time";

    document.getElementById("sehriTime").innerText =
        sehriTime;

    document.getElementById("iftarTime").innerText =
        iftarTime;
}


// =====================================
// MAKE PRAYER DATE
// =====================================

function makePrayerDate(time, date) {

    const match = time.match(/\d{1,2}:\d{2}/);

    if (!match) return null;

    const [hour, minute] =
        match[0].split(":").map(Number);

    const result = new Date(date);

    result.setHours(hour, minute, 0, 0);

    return result;
}


// =====================================
// NEXT PRAYER COUNTDOWN
// =====================================

function updateCountdown() {

    if (!todayPrayerTimes || !tomorrowPrayerTimes) return;

    const now = new Date();

    const prayers = [
        "Fajr",
        "Dhuhr",
        "Asr",
        "Maghrib",
        "Isha"
    ];

    let nextPrayer = null;

    for (const prayer of prayers) {

        const prayerDate = makePrayerDate(
            todayPrayerTimes[prayer],
            now
        );

        if (prayerDate && prayerDate > now) {

            nextPrayer = {
                name: prayer,
                date: prayerDate
            };

            break;
        }
    }

    if (!nextPrayer) {

        const tomorrow = new Date(now);

        tomorrow.setDate(tomorrow.getDate() + 1);

        nextPrayer = {
            name: "Fajr",
            date: makePrayerDate(
                tomorrowPrayerTimes.Fajr,
                tomorrow
            )
        };
    }

    if (!nextPrayer || !nextPrayer.date) return;

    const difference = Math.max(
        0,
        Math.floor((nextPrayer.date - now) / 1000)
    );

    const hours = String(
        Math.floor(difference / 3600)
    ).padStart(2, "0");

    const minutes = String(
        Math.floor((difference % 3600) / 60)
    ).padStart(2, "0");

    const seconds = String(
        difference % 60
    ).padStart(2, "0");

    const label =
        currentLanguage === "bn"
            ? "পরবর্তী নামাজ: "
            : "Next Prayer: ";

    document.getElementById("nextPrayer").innerText =
        label + prayerNames[currentLanguage][nextPrayer.name];

    document.getElementById("countdown").innerText =
        `${hours}:${minutes}:${seconds}`;
}


// =====================================
// LIVE WEATHER - SHARIATPUR
// =====================================

async function loadWeather() {

    const weatherInfo =
        document.getElementById("weatherInfo");

    const weatherIcon =
        document.querySelector(".weather-icon");

    try {

        const url =
            "https://api.open-meteo.com/v1/forecast" +
            "?latitude=23.22" +
            "&longitude=90.35" +
            "&current=temperature_2m,relative_humidity_2m,weather_code,is_day" +
            "&hourly=precipitation_probability" +
            "&timezone=Asia%2FDhaka" +
            "&forecast_days=1";

        const response = await fetch(url);

        if (!response.ok) {
            throw new Error("Weather API request failed");
        }

        const data = await response.json();

        const current = data.current;

        const temperature =
            Math.round(current.temperature_2m);

        const humidity =
            current.relative_humidity_2m;

        const weatherCode =
            current.weather_code;

        const weatherTypes = {

            0: ["পরিষ্কার আকাশ", "Clear Sky", "☀"],
            1: ["প্রায় পরিষ্কার", "Mainly Clear", "🌤"],
            2: ["আংশিক মেঘলা", "Partly Cloudy", "⛅"],
            3: ["মেঘলা", "Overcast", "☁"],
            45: ["কুয়াশা", "Fog", "🌫"],
            48: ["ঘন কুয়াশা", "Fog", "🌫"],
            51: ["হালকা গুঁড়ি বৃষ্টি", "Light Drizzle", "🌦"],
            53: ["গুঁড়ি বৃষ্টি", "Drizzle", "🌦"],
            55: ["ভারী গুঁড়ি বৃষ্টি", "Heavy Drizzle", "🌧"],
            61: ["হালকা বৃষ্টি", "Light Rain", "🌦"],
            63: ["বৃষ্টি", "Rain", "🌧"],
            65: ["ভারী বৃষ্টি", "Heavy Rain", "🌧"],
            80: ["বৃষ্টির ঝরনা", "Rain Showers", "🌦"],
            81: ["বৃষ্টি", "Rain Showers", "🌧"],
            82: ["ভারী বৃষ্টি", "Heavy Showers", "⛈"],
            95: ["বজ্রবৃষ্টি", "Thunderstorm", "⛈"],
            96: ["শিলাসহ বজ্রবৃষ্টি", "Thunderstorm", "⛈"],
            99: ["তীব্র বজ্রবৃষ্টি", "Heavy Thunderstorm", "⛈"]

        };

        const weather =
            weatherTypes[weatherCode] ||
            ["আবহাওয়ার তথ্য", "Weather", "🌤"];

        const currentHour =
            current.time.slice(0, 13);

        const hourIndex =
            data.hourly.time.findIndex(
                time => time.slice(0, 13) === currentHour
            );

        let rainChance = "--";

        if (hourIndex !== -1) {
            rainChance =
                data.hourly.precipitation_probability[hourIndex];
        }

        const isBangla = currentLanguage === "bn";

        const condition =
            isBangla ? weather[0] : weather[1];

        const humidityLabel =
            isBangla ? "আর্দ্রতা" : "Humidity";

        const rainLabel =
            isBangla ? "বৃষ্টির সম্ভাবনা" : "Rain Chance";

        weatherIcon.innerText = weather[2];

        weatherInfo.innerHTML = `

            <div class="weather-temperature">
                ${temperature}°C
            </div>

            <div class="weather-condition">
                ${condition}
            </div>

            <div class="weather-details">
                💧 ${humidityLabel}: ${humidity}%
            </div>

            <div class="weather-details">
                🌧 ${rainLabel}: ${rainChance}%
            </div>

        `;

    } catch (error) {

        console.error("Weather Error:", error);

        weatherInfo.innerText =
            currentLanguage === "bn"
                ? "আবহাওয়ার তথ্য পাওয়া যায়নি"
                : "Weather unavailable";

    }
}


// =====================================
// START APPLICATION
// =====================================

updateClock();

loadHijriDate();

loadPrayerTimes();

loadWeather();


// Update clock every second
setInterval(updateClock, 1000);


// Update countdown every second
setInterval(updateCountdown, 1000);


// Refresh weather every 15 minutes
setInterval(loadWeather, 15 * 60 * 1000);


// =====================================
// NEW DAY CHECK
// =====================================

setInterval(() => {

    const currentDate = getDateString(new Date());

    if (currentDate !== loadedDate) {

        loadPrayerTimes();

        loadHijriDate();

    }

}, 60000);

import speech_recognition as sr
import pyttsx3
from commands import make_commands

NOM = "Nurfayz"
KALIT_SOZLAR = ["salom yoda", "salom yo'da", "salom yoda"]

engine = pyttsx3.init()
r = sr.Recognizer()


def gapir(matn):
    print("Yoda:", matn)
    engine.say(matn)
    engine.runAndWait()


def tingla():
    with sr.Microphone() as manba:
        r.adjust_for_ambient_noise(manba, duration=0.5)
        audio = r.listen(manba, phrase_time_limit=5)
    try:
        return r.recognize_google(audio, language="uz-UZ").lower()
    except Exception:
        return ""


def main():
    buyruqlar = make_commands(gapir)
    faol = False
    print("Yoda ishga tushdi. 'Salom Yoda' deb ayting...")

    while True:
        matn = tingla()
        if not matn:
            continue
        print("Eshitdim:", matn)

        if any(k in matn for k in KALIT_SOZLAR):
            faol = True
            gapir("Salom, " + NOM)
            continue

        if faol:
            for kalit, funksiya in buyruqlar.items():
                if kalit in matn:
                    funksiya()
                    break
            else:
                gapir("Buyruqni tushunmadim")


if __name__ == "__main__":
    main()

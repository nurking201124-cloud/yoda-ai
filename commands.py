import datetime
import webbrowser


def make_commands(gapir):
    def chiroq_yoq():
        # Kompyuterda fonar yo'q. Telefon (Android) versiyasida haqiqiy fonar yoqiladi.
        gapir("Chiroq yoqildi")

    def chiroq_ochir():
        gapir("Chiroq o'chirildi")

    def vaqt():
        gapir("Hozir soat " + datetime.datetime.now().strftime("%H:%M"))

    def sana():
        gapir("Bugun " + datetime.datetime.now().strftime("%d.%m.%Y"))

    def youtube():
        webbrowser.open("https://youtube.com")
        gapir("YouTube ochildi")

    def google():
        webbrowser.open("https://google.com")
        gapir("Google ochildi")

    # Yangi buyruq qo'shish: shu lug'atga bitta qator yozing
    return {
        "chiroqni yoq": chiroq_yoq,
        "chiroqni o'chir": chiroq_ochir,
        "soat nechi": vaqt,
        "bugun nechanchi": sana,
        "youtube": youtube,
        "google": google,
    }

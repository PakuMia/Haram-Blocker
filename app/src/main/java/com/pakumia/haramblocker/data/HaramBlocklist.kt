package com.pakumia.haramblocker.data

object HaramBlocklist {
    private val adultDomains = setOf(
        "pornhub.com", "xvideos.com", "xnxx.com", "redtube.com", "tube8.com",
        "youporn.com", "extremetube.com", "porno365.com", "youjizz.com",
        "beeg.com", "iporntv.com", "chaturbate.com", "adultfriendfinder.com",
        "penthouse.com", "myfreecams.com", "camsoda.com", "cam4.com",
        "flirt4free.com", "stripwebcams.com", "lj.rosenstein.com", "imagefap.com",
        "hentai.com", "nhentai.net", "doujinshi.org", "sexta.com.br",
        "live.com", "wnstyle.ru", "kaktus.com.br", "cam.clix.pt",
        "sexdatingonline.com", "tnaflix.com", "drtuber.com", "fuq.com",
        "keez.com", "moviesand.com", "slutload.com", "xxx-porno.com",
        "pornomatic.org", "porno-russian.com", "pornovore.com", "spankbang.com",
        "redd.it/NSFW", "webcamcash.com", "cam4live.com", "freakycam.com",
        "livecamnetwork.com", "camsrips.com", "hardcoretube.com", "tubepornstars.com",
        "adulting.today", "erome.com", "cum-pussy.com", "pornvideosx.com"
    )

    private val gamblingDomains = setOf(
        "bet365.com", "pokerstars.com", "betfair.com", "bwin.com", "888.com",
        "paddy-power.com", "william-hill.com", "ladbrokes.com", "betvictor.com",
        "888poker.com", "partypoker.com", "wpt.com", "wsop.com",
        "888sport.com", "gamebookers.com", "betclic.com", "bettingexpert.com",
        "bovada.lv", "betadonis.com", "5dimes.eu", "smarkets.com",
        "unibet.com", "expekt.com", "betsson.com", "888casino.com",
        "bgo.com", "betinternet.com", "gamebookmakers.com", "betway.com",
        "maxbet.com", "casinoeuro.com", "jockeybet.com", "betclick.com",
        "betfred.com", "gambling.com", "odds-bettor.com", "betonsports.eu",
        "casinotropez.com", "luckynugget.com", "rushmore.com", "betluck.com",
        "playojo.com", "casinodot.com", "casinobadge.com", "casinocasino.com",
        "mrcasino.com", "caesars.com", "betmgm.com", "draftkings.com",
        "fanduel.com", "pointsbet.com", "playtech.com", "igt.com"
    )

    private val datingDomains = setOf(
        "tinder.com", "bumble.com", "hinge.com", "match.com", "eharmony.com",
        "okcupid.com", "pof.com", "zoosk.com", "plenty-of-fish.com", "badoo.com",
        "facebook-dating.com", "tantan.com", "momo.com", "momo-app.com",
        "meetup.com", "tagged.com", "meetic.com", "loveflutter.com",
        "hinge.co", "jeeves.com", "spark.com", "qeep.com",
        "wechat.com", "qq.com", "instagram.com", "snapchat.com",
        "sugardaddy.com", "seekingarrangement.com", "millionairematch.com",
        "silversingles.com", "ourtime.com", "eharmony.co.uk", "match.co.uk",
        "muslimmatch.com", "christianmingle.com", "jswipe.com", "lovoo.com",
        "her.com", "jackd.mobi", "grindr.com", "scruff.com",
        "match-pref.com", "bondage.com", "aff.com", "livejasmine.com"
    )

    private val alcoholDrugsDomains = setOf(
        "vivino.com", "drizly.com", "totalwine.com", "bindanddelivery.com",
        "grubhub.com", "doordash.com", "ubereats.com", "weedmaps.com",
        "leafly.com", "dutchie.com", "medmen.com", "cresco.com",
        "veriheal.com", "eaze.com", "helloyesdelivery.com", "blaze.me",
        "bhang.com", "drinkprime.com", "instacart.com", "beer-advocate.com",
        "ratebeer.com", "snapshotbotanicals.com", "medbox.com", "dispensaries.com",
        "beersmith.com", "brewersfriend.com", "untappd.com", "birra.it",
        "amazon.com-alcohol", "walmart.com", "target.com", "kroger.com",
        "beveragebiz.com", "vintageportwine.com", "spiritsdb.com", "cocktaildb.com"
    )

    private val violenceDomains = setOf(
        "bestgore.com", "goregrish.com", "ogrish.com", "morbidreality.com",
        "watchpeopledie.com", "deathlist.net", "documenting-reality.com",
        "crime-scene.com", "death.com", "heavyhits.net", "gruesome-gore.com"
    )

    fun getActiveDomains(prefs: PrefsManager): Set<String> {
        val activeDomains = mutableSetOf<String>()

        if (prefs.blockAdult) activeDomains.addAll(adultDomains)
        if (prefs.blockGambling) activeDomains.addAll(gamblingDomains)
        if (prefs.blockDating) activeDomains.addAll(datingDomains)
        if (prefs.blockAlcohol) activeDomains.addAll(alcoholDrugsDomains)
        if (prefs.blockViolence) activeDomains.addAll(violenceDomains)

        activeDomains.addAll(prefs.getCustomBlocklist())
        activeDomains.removeAll(prefs.getCustomWhitelist())

        return activeDomains
    }
}

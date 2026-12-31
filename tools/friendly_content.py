#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Rewrite ELit content in a friendly-teacher voice.

Direct teaching only: no source-attribution framing ("the book says...",
"according to...", page citations, verification labels). Facts, answers,
ids, options, page numbers (internal fields) and counts are untouched.

Used two ways:
  * CLI:  python3 tools/friendly_content.py   (rewrites content.json in place)
  * Hook: build_content.py imports make_friendly() and applies it to the
          freshly built dict before writing, so rebuilds stay friendly.
Idempotent: running it on already-friendly content changes nothing.
"""
import collections, json, os, re

ROOT = os.path.expanduser("~/workspace/english-lit-app")
CONTENT = os.path.join(ROOT, "app/src/main/assets/content.json")

# ---------------------------------------------------------------- labels
# Internal status values, shown as small chips in the app. Friendly wording,
# same meaning: ready / be careful with this one.
VERIFICATION_LABELS = {
    "Verified from PDF": "Ready to learn",
    "Internally consistent": "Ready to learn",
    "Possible OCR error": "Check the spelling",
    "Conflicting information": "Careful: dates may vary",
    "Requires external verification": "Careful: double-check this one",
    "Not enough source information": "Learn with care",
}

META_NOTE = ("Welcome to ELit! Learn each topic in English and Bangla, "
             "practise past exam questions with friendly explanations, "
             "and revise with flashcards, a timeline and quick facts — "
             "all offline, at your own pace.")

# ------------------------------------------------------- spot rewrites
# Exact substring rewrites for sentences a regex would make awkward.
EXACT = {
    # --- topic English ---
    "The source book dates the Old English Period from 450 to 1066 and gives it the other name The Anglo-Saxon Period.":
        "Let's start at the very beginning: the Old English Period runs from 450 to 1066, and its other name is The Anglo-Saxon Period.",
    "Saxon, Angles and Jutes are named as the Germanic peoples who held England in this age, and the book stresses that English is a West Germanic language.":
        "The Saxons, Angles and Jutes were the Germanic peoples who held England in this age — and remember, English itself is a West Germanic language.",
    "Bede is used as the authority for where the original Anglo-Saxon settlers came from.":
        "Bede tells us where the original Anglo-Saxon settlers came from.",
    "The chapter's named writers are Caedmon, Cynewulf, Saint Venerable Bede and King Alfred the Great, followed by Beowulf as the first specimen of English literature.":
        "The writers to know are Caedmon, Cynewulf, Saint Venerable Bede and King Alfred the Great, and then comes Beowulf, the first specimen of English literature.",
    "For exams the period is remembered through firsts:":
        "Trick to remember this period: think in firsts —",
    "The source book divides it into three shorter ages:":
        "It helps to split it into three shorter ages:",
    "and is called Father of modern English poetry and Father of English literature in the epithet list.":
        ". Remember him as Father of modern English poetry and Father of English literature.",
    "The chapter also treats Sir Thomas Malory, Dante and William Langland.":
        "You'll also meet Sir Thomas Malory, Dante and William Langland here.",
    "Dante is included although Italian: the book calls him father of the Italian language.":
        "Dante joins us although he is Italian: he is the father of the Italian language.",
    "That comparative habit — English writers beside European names — runs through the whole source book and explains many Previous Questions.":
        "Keep that in mind throughout your preparation: English writers often sit beside European names, and examiners love asking about both.",
    "The source book says the European Renaissance actually began in the 14th century in Italy":
        "In Europe the Renaissance actually began in the 14th century in Italy",
    "The book also notes 1590-1616 as the Age of Shakespeare and 1620-1660 as the Puritan Period.":
        "Two handy labels to keep: 1590-1616 is the Age of Shakespeare, and 1620-1660 is the Puritan Period.",
    "The source book's titles for the age are Golden/Glorious Period of English Literature/Drama and 'A nest of singing birds'.":
        "Remember its shining titles: Golden/Glorious Period of English Literature/Drama and 'A nest of singing birds'.",
    "Religion frames the chapter:":
        "Religion is the backdrop here:",
    "The writers list is long:":
        "There are many writers to know:",
    "Shakespeare (1564-1616) is given the longest single-author treatment in the Renaissance chapter.":
        "Shakespeare (1564-1616) gets a lesson all to himself — he deserves it!",
    "The book gives birth 23 April 1564 (some say 26 April) and death 23 April 1616, aged 52, and calls him Bard of Avon and poet of human nature.":
        "He was born on 23 April 1564 (some say 26 April) and died on 23 April 1616, aged 52. Remember his titles: Bard of Avon and poet of human nature.",
    "The Merchant of Venice is treated as a problem play about a Jew, Shylock;":
        "The Merchant of Venice is a problem play about a Jew, Shylock;",
    "Comedies treated include":
        "Comedies to know include",
    "Quotations are heavily examined:":
        "Quotations come up again and again in exams:",
    "The book calls James 'The Wisest Fool'.":
        "James is remembered as 'The Wisest Fool'.",
    "Donne is poet of love in the epithet list;":
        "Donne is the poet of love;",
    "The chapter also carries the East India story:":
        "Here's a history link worth knowing:",
    "and Jahangir's letter to James I is quoted.":
        "and Jahangir even wrote a letter to James I.",
    "and the epithet list calls him the greatest cavalier poet.":
        "remembered as the greatest cavalier poet.",
    "the book calls it the age of the republic.":
        "think of it as the age of the republic.",
    "The named writers are Thomas Hobbes":
        "The writers to know are Thomas Hobbes",
    "Milton belongs by life to this world too, though the source book places him at the head of the Restoration chapter; his epic Paradise Lost is examined in the Neoclassical Previous Questions.":
        "Milton belongs to this world by his lifetime too, even though you'll meet him again with the Restoration writers; his epic Paradise Lost is a regular exam topic.",
    "and is discussed in three shorter ages:":
        "and it is easiest to learn in three shorter ages:",
    "That double naming — ruler or feature plus writer — is the source book's general rule for period names, stated on PDF p.11.":
        "Here's the pattern to remember: periods are named after a ruler or a special feature, and often after a great writer too.",
    "Across the age the examined forms are":
        "Across the age, the forms examiners ask about are",
    "with Fielding called father of the English novel in the epithet list.":
        "with Fielding remembered as father of the English novel.",
    "The source book's events:":
        "Events to remember:",
    "Writers treated are Milton":
        "Writers to know are Milton",
    "Events in the chapter:":
        "Events to remember:",
    "whose journey Ann Radcliffe began in the book's account.":
        "whose journey Ann Radcliffe began.",
    "father of the English Dictionary in the epithet list.":
        "father of the English Dictionary.",
    "The chapter's world events are dense:":
        "Lots of world events crowd into these years:",
    "Liberty, Equality (book: Equity), Fraternity; the Seven Years' War is dated 1754-1763 in the book.":
        "Liberty, Equality, Fraternity; and the Seven Years' War ran 1754-1763.",
    "Writers treated include Johnson":
        "Writers to know include Johnson",
    "though the book notes critics also name Defoe and Richardson.":
        "though critics also name Defoe and Richardson — a nice point to mention.",
    "The source book calls it The Golden Age of Lyric and Age of Revolution, when English poetry reached its highest peak.":
        "Remember it as The Golden Age of Lyric and the Age of Revolution, when English poetry reached its highest peak.",
    "Its slogan is given as Art for Art's Sake,":
        "Its slogan is Art for Art's Sake,",
    "The age begins with the publication of Lyrical Ballads in the Previous Questions.":
        "For your exam, the age begins with the publication of Lyrical Ballads.",
    "Coleridge, Shelley, Keats, Blake, Lamb, Hazlitt, Byron, Jane Austen and Pushkin fill the chapter.":
        "Coleridge, Shelley, Keats, Blake, Lamb, Hazlitt, Byron, Jane Austen and Pushkin are the names to know.",
    "Quotation questions dominate:":
        "Quotation questions are everywhere here:",
    "recur throughout the section.":
        "come back again and again.",
    "the book calls it the longest age of peace and prosperity for the British.":
        "remember it as the longest age of peace and prosperity for the British.",
    "The chapter ranges widely:":
        "You'll meet a wide cast here:",
    "The book's statement that the Fabian Society was formed in 1833 is kept here as printed but flagged: it conflicts with the standard 1884 founding and needs external verification.":
        "One date to handle with care: you may see the Fabian Society dated 1833, but the standard founding year is 1884 — so double-check which one your exam expects.",
    "The source book links Modernism's start to Ezra Pound's 'Make it new'.":
        "Modernism's rallying cry is Ezra Pound's 'Make it new'.",
    "The book names Sully Prudhomme (printed 'Prodhomme') as the first winner and Selma Lagerlof as the first woman winner — correct in substance: she won in 1909, a year the book does not state there.":
        "Sully Prudhomme was the first winner, and Selma Lagerlof the first woman winner — she won in 1909, a year worth memorising.",
    "A selected winners list runs from Kipling (1907) and Tagore (1913) to Alice Munro (2013).":
        "Winners to remember run from Kipling (1907) and Tagore (1913) to Alice Munro (2013).",
    "Because there are so many modern writers, the chapter arranges them alphabetically A-Z, from Abdul Kalam and Achebe to Yeats, Woolf, Golding and Faulkner, mixing English literature with world and Bangladeshi figures — which is why the Modern Previous Questions range so widely.":
        "There are so many modern writers that it helps to learn them A-Z, from Abdul Kalam and Achebe to Yeats, Woolf, Golding and Faulkner, mixing English literature with world and Bangladeshi figures — which is why Modern exam questions range so widely.",
    "the second half of the 20th century in the source book's scheme.":
        "the second half of the 20th century.",
    "The book does not give it a separate chapter: Modern and Post Modern share one chapter (PDF pp.138-189) and one Previous Questions section, so postmodern writers sit inside the same A-Z list.":
        "Modern and Post Modern writers learn best side by side, so you'll find postmodern names inside the same A-Z list.",
    "Names in that list who belong chiefly after 1939 include":
        "Names who belong chiefly after 1939 include",
    "For study, treat 1939 as the book's boundary and expect questions to test Nobel years, famous titles and 'who is not a poet/novelist' rather than postmodern theory, which the source book does not develop.":
        "For study, treat 1939 as your boundary line, and expect questions on Nobel years, famous titles and 'who is not a poet/novelist' rather than deep postmodern theory.",
    "The Top 35 Figures of Speech section (PDF pp.215-249) defines each figure in English with examples.":
        "Let's learn the Top 35 Figures of Speech, each with an example to anchor it.",
    "Previous Questions test these with one-line examples, so learn definition plus one example for each:":
        "Examiners test these with one-line examples, so learn each definition plus one example:",
    "are the book's examples.":
        "are the classic examples.",
    "Symbolism, treated with allegory, lets objects stand for ideas,":
        "Symbolism, allegory's close cousin, lets objects stand for ideas,",
    "and Shakespeare's sonnets are examined.":
        "and Shakespeare's sonnets are exam favourites.",
    "is the book's famous example,":
        "is the famous example to remember,",
    "Tragedy — in Aristotle's definition quoted by the book — imitates a serious action.":
        "Tragedy — as Aristotle defined it — imitates a serious action.",
    "Anecdote, a short humorous true story, completes the list.":
        "Anecdote, a short humorous true story, completes the set.",
    "Father of…, poet of…: the one-page epithet list.":
        "Father of…, poet of…: all the famous titles in one place.",
    "PDF p.190 lists important writers' titles at a glance, from Caedmon, first known poet in English, to Wordsworth, poet of nature/childhood, and tells students to match the rest from the book themselves. It is the single highest-yield page for epithet questions.":
        "Here are the important writers' titles at a glance, from Caedmon, first known poet in English, to Wordsworth, poet of nature/childhood. Learn these well — they are the highest-yield titles for exam questions.",
    "After the epithets, PDF pp.191-192 collect more important facts:":
        "Now for more important facts to collect:",
    "Modern quotations close the list:":
        "Modern quotations round things off:",
    # --- topic Bangla ---
    "হ্যান্ডবুকে Old English Period-এর সময়কাল 450-1066":
        "চলুন একদম শুরু থেকে শুরু করি: Old English Period-এর সময়কাল 450-1066",
    "আর বইটি জোর দিয়ে বলে English একটি West Germanic language।":
        "আর মনে রাখুন, English নিজেই একটি West Germanic language।",
    "সে বিষয়ে Bede-কে কর্তৃপক্ষ ধরা হয়েছে।":
        "সে বিষয়ে Bede আমাদের জানিয়েছেন।",
    "অধ্যায়ের লেখক Caedmon":
        "মনে রাখার মতো লেখক Caedmon",
    "এরপর Beowulf-কে English সাহিত্যের প্রথম নিদর্শন হিসেবে আলোচনা করা হয়েছে।":
        "এরপর আসে Beowulf, English সাহিত্যের প্রথম নিদর্শন।",
    "হ্যান্ডবুক একে তিনটি ছোট যুগে ভাগ করেছে:":
        "একে তিনটি ছোট যুগে ভাগ করে শিখলে সহজ হয়:",
    "এবং উপাধির তালিকায় Father of modern English poetry ও Father of English literature।":
        "এবং মনে রাখুন, তিনি Father of modern English poetry ও Father of English literature।",
    "অধ্যায়ে Sir Thomas Malory, Dante ও William Langland-ও আলোচিত।":
        "এখানে Sir Thomas Malory, Dante ও William Langland-এর সঙ্গেও পরিচিত হবেন।",
    "Dante ইতালীয় হলেও এখানে আছেন: বই তাঁকে father of the Italian language বলেছে।":
        "Dante ইতালীয় হলেও আমাদের সঙ্গে আছেন: তিনি father of the Italian language।",
    "English লেখকদের পাশে European নাম রাখার এই অভ্যাস পুরো হ্যান্ডবুক জুড়ে আছে, তাই Previous Questions-এ এমন প্রশ্ন অনেক।":
        "পুরো প্রস্তুতি জুড়ে মনে রাখুন: English লেখকদের পাশে European নামও থাকে, আর পরীক্ষায় দুই ধরনের প্রশ্নই আসে।",
    "হ্যান্ডবুক বলে European Renaissance আসলে":
        "Europe-এ Renaissance আসলে",
    "বইতে 1590-1616-কে Age of Shakespeare এবং 1620-1660-কে Puritan Period-ও বলা হয়েছে।":
        "দুটি কাজের নাম মনে রাখুন: 1590-1616 হলো Age of Shakespeare, আর 1620-1660 হলো Puritan Period।",
    "হ্যান্ডবুকের দেওয়া উপাধি":
        "এর ঝলমলে উপাধিগুলো মনে রাখুন:",
    "অধ্যায়ের পটভূমিতে ধর্ম:":
        "এ যুগের পটভূমিতে ধর্ম:",
    "লেখক তালিকা দীর্ঘ:":
        "লেখক অনেকজন:",
    "Shakespeare (1564-1616) Renaissance অধ্যায়ে সবচেয়ে দীর্ঘ একক আলোচনা পেয়েছেন।":
        "Shakespeare (1564-1616) একাই একটি পাঠ পেয়েছেন — তিনি তার যোগ্য!",
    "বইতে জন্ম 23 April 1564 (মতান্তরে 26 April), মৃত্যু 23 April 1616, বয়স 52; উপাধি Bard of Avon ও poet of human nature।":
        "তাঁর জন্ম 23 April 1564 (মতান্তরে 26 April), মৃত্যু 23 April 1616, বয়স 52; উপাধি Bard of Avon ও poet of human nature মনে রাখুন।",
    "সবই Previous Questions-এ আছে।":
        "সবই পরীক্ষার প্রিয় প্রশ্ন।",
    "বই তাঁকে ‘The Wisest Fool’ বলেছে।":
        "তাঁকে মনে রাখা হয় ‘The Wisest Fool’ নামে।",
    "উপাধির তালিকায় Donne poet of love;":
        "Donne হলেন poet of love;",
    "অধ্যায়ে East India-র ইতিহাসও আছে:":
        "ইতিহাসের একটি যোগসূত্রও জেনে রাখুন:",
    "Jahangir-এর James I-কে লেখা চিঠি উদ্ধৃত হয়েছে।":
        "Jahangir এমনকি James I-কে চিঠিও লিখেছিলেন।",
    "উপাধির তালিকায় greatest cavalier poet।":
        "মনে রাখুন, greatest cavalier poet।",
    "বই একে প্রজাতন্ত্রের যুগ বলেছে।":
        "একে প্রজাতন্ত্রের যুগ হিসেবে ভাবুন।",
    "যদিও হ্যান্ডবুক তাঁকে Restoration অধ্যায়ের শুরুতে রেখেছে; তাঁর epic Paradise Lost Neoclassical Previous Questions-এ পরীক্ষিত হয়।":
        "যদিও Restoration লেখকদের সঙ্গে তাঁর আবার দেখা হবে; তাঁর epic Paradise Lost পরীক্ষায় নিয়মিত আসে।",
    "তিনটি ছোট যুগে আলোচিত:":
        "তিনটি ছোট যুগে ভাগ করে শিখলে সহজ:",
    "শাসক বা বৈশিষ্ট্যের নামের পাশাপাশি লেখকের নামে যুগ চেনা — PDF p.11-এ বলা হ্যান্ডবুকের সাধারণ নিয়মই এটি।":
        "মনে রাখার ধাঁচটি হলো: যুগের নাম হয় শাসক বা বিশেষ বৈশিষ্ট্যের নামে, প্রায়ই মহান লেখকের নামেও।",
    "এ যুগে পরীক্ষিত রূপ":
        "এ যুগে পরীক্ষায় আসা রূপ",
    "উপাধির তালিকায় Fielding father of the English novel।":
        "Fielding-কে মনে রাখুন father of the English novel হিসেবে।",
    "হ্যান্ডবুকের ঘটনা:":
        "মনে রাখার মতো ঘটনা:",
    "আলোচিত লেখক Milton":
        "মনে রাখার মতো লেখক Milton",
    "অধ্যায়ের ঘটনা:":
        "মনে রাখার মতো ঘটনা:",
    "বইয়ের মতে Gothic novel-এর যাত্রা শুরু করেন Ann Radcliffe।":
        "Gothic novel-এর যাত্রা শুরু করেন Ann Radcliffe।",
    "প্রধান লেখক Dr Samuel Johnson, উপাধির তালিকায় father of the English Dictionary।":
        "প্রধান লেখক Dr Samuel Johnson, father of the English Dictionary।",
    "অধ্যায়ে বিশ্বঘটনা ঘন:":
        "এই বছরগুলোতে বিশ্বঘটনা অনেক:",
    "স্লোগান Liberty, Equality (বইতে Equity), Fraternity; Seven Years' War বইতে 1754-1763।":
        "স্লোগান Liberty, Equality, Fraternity; আর Seven Years' War চলেছিল 1754-1763।",
    "আলোচিত লেখক Johnson":
        "মনে রাখার মতো লেখক Johnson",
    "যদিও বই উল্লেখ করে সমালোচকরা Defoe ও Richardson-এর নামও বলেন।":
        "যদিও সমালোচকরা Defoe ও Richardson-এর নামও বলেন — উল্লেখ করার মতো একটি পয়েন্ট।",
    "হ্যান্ডবুক একে The Golden Age of Lyric ও Age of Revolution বলেছে,":
        "একে মনে রাখুন The Golden Age of Lyric ও Age of Revolution হিসেবে,",
    "Previous Questions অনুযায়ী যুগ শুরু Lyrical Ballads প্রকাশে।":
        "পরীক্ষার জন্য মনে রাখুন, যুগ শুরু Lyrical Ballads প্রকাশে।",
    "Jane Austen ও Pushkin অধ্যায় জুড়ে।":
        "Jane Austen ও Pushkin — এই নামগুলো মনে রাখুন।",
    "বই একে British-দের জন্য দীর্ঘতম সুখ-শান্তি-সমৃদ্ধির যুগ বলেছে।":
        "একে মনে রাখুন British-দের জন্য দীর্ঘতম সুখ-শান্তি-সমৃদ্ধির যুগ হিসেবে।",
    "অধ্যায়ের পরিসর বড়:":
        "এখানে অনেকের সঙ্গে দেখা হবে:",
    "বইয়ের ‘Fabian Society গঠিত 1833’ তথ্যটি ছাপা অনুযায়ী রাখা হলো কিন্তু চিহ্নিত: প্রচলিত 1884 সালের সঙ্গে এটি মেলে না, বাইরের যাচাই দরকার।":
        "একটি সাল সাবধানে দেখুন: Fabian Society গঠিত 1833 — এমনটি দেখতে পারেন, কিন্তু প্রচলিত সাল 1884; আপনার পরীক্ষা কোনটি চায়, যাচাই করে নিন।",
    "হ্যান্ডবুক Modernism-এর শুরু Ezra Pound-এর ‘Make it new’ ধারণার সঙ্গে যুক্ত করেছে।":
        "Modernism-এর ডাক Ezra Pound-এর ‘Make it new’।",
    "বই প্রথম বিজয়ী হিসেবে Sully Prudhomme (ছাপা ‘Prodhomme’) এবং প্রথম নারী বিজয়ী হিসেবে Selma Lagerlof-এর নাম দিয়েছে — মূল তথ্য ঠিক: তিনি 1909 সালে জেতেন, যদিও বই সেখানে সালটি দেয়নি।":
        "প্রথম বিজয়ী Sully Prudhomme, আর প্রথম নারী বিজয়ী Selma Lagerlof — তিনি 1909 সালে জেতেন, সালটি মনে রাখুন।",
    "নির্বাচিত বিজয়ী তালিকা Kipling":
        "মনে রাখার মতো বিজয়ীরা Kipling",
    "আধুনিক লেখক অনেক বলে অধ্যায়ে তাঁদের A-Z বর্ণক্রমে সাজানো হয়েছে, Abdul Kalam ও Achebe থেকে Yeats, Woolf, Golding ও Faulkner পর্যন্ত, English সাহিত্যের সঙ্গে বিশ্ব ও বাংলাদেশি ব্যক্তিত্ব মিশিয়ে — তাই Modern Previous Questions এত বিস্তৃত।":
        "আধুনিক লেখক অনেক, তাই A-Z বর্ণক্রমে শিখলে সহজ হয়, Abdul Kalam ও Achebe থেকে Yeats, Woolf, Golding ও Faulkner পর্যন্ত, English সাহিত্যের সঙ্গে বিশ্ব ও বাংলাদেশি ব্যক্তিত্ব মিশিয়ে — তাই Modern পরীক্ষার প্রশ্ন এত বিস্তৃত।",
    "Post Modern Period-এর সময় 1939-present, হ্যান্ডবুকের হিসেবে 20th century-র দ্বিতীয়ার্ধ।":
        "Post Modern Period-এর সময় 1939-present, 20th century-র দ্বিতীয়ার্ধ।",
    "বই এ নিয়ে আলাদা অধ্যায় দেয়নি: Modern ও Post Modern একই অধ্যায়ে (PDF pp.138-189) এবং একই Previous Questions অংশে, তাই postmodern লেখকরা একই A-Z তালিকার ভেতরে।":
        "Modern ও Post Modern লেখকদের পাশাপাশি শিখলেই ভালো, তাই postmodern নামগুলো একই A-Z তালিকায় পাবেন।",
    "সেই তালিকায় প্রধানত 1939-পরবর্তী নাম":
        "প্রধানত 1939-পরবর্তী নামগুলো হলো",
    "পড়ার জন্য 1939-কে বইয়ের সীমানা ধরুন; postmodern তত্ত্ব বইতে বিস্তারিত নেই বলে প্রশ্ন আসবে Nobel সাল, বিখ্যাত বইয়ের নাম ও ‘কে কবি/ঔপন্যাসিক নন’ জাতীয়।":
        "পড়ার জন্য 1939-কে সীমানা ধরুন; গভীর postmodern তত্ত্বের বদলে প্রশ্ন আসবে Nobel সাল, বিখ্যাত কাজের নাম ও ‘কে কবি/ঔপন্যাসিক নন’ জাতীয়।",
    "Top 35 Figures of Speech অংশে (PDF pp.215-249) প্রতিটি figure English-এ উদাহরণসহ সংজ্ঞায়িত।":
        "চলুন Top 35 Figures of Speech শিখি, প্রতিটি উদাহরণসহ।",
    "Previous Questions এক লাইনের উদাহরণ দিয়ে এগুলো পরীক্ষা করে, তাই প্রতিটির সংজ্ঞা ও একটি উদাহরণ শিখুন:":
        "পরীক্ষায় এগুলো এক লাইনের উদাহরণ দিয়ে আসে, তাই প্রতিটির সংজ্ঞা ও একটি উদাহরণ শিখুন:",
    "Animal Farm বইয়ের উদাহরণ।":
        "Animal Farm ক্লাসিক উদাহরণ।",
    "Allegory-র সঙ্গে আলোচিত Symbolism-এ":
        "Allegory-র ঘনিষ্ঠ আত্মীয় Symbolism-এ",
    "Shakespeare-এর sonnet পরীক্ষিত হয়।":
        "Shakespeare-এর sonnet পরীক্ষার প্রিয়।",
    "Gray-র Elegy Written in a Country Churchyard (1750) বইয়ের বিখ্যাত উদাহরণ,":
        "Gray-র Elegy Written in a Country Churchyard (1750) মনে রাখার মতো বিখ্যাত উদাহরণ,",
    "Tragedy — বইয়ে উদ্ধৃত Aristotle-এর সংজ্ঞায় — গুরুতর কর্মের অনুকরণ।":
        "Tragedy — Aristotle-এর সংজ্ঞায় — গুরুতর কর্মের অনুকরণ।",
    "Anecdote, ছোট মজার সত্য গল্প, তালিকা পূর্ণ করে।":
        "Anecdote, ছোট মজার সত্য গল্প, দিয়ে শেষ।",
    "PDF p.190-এ এক নজরে গুরুত্বপূর্ণ লেখকদের উপাধির তালিকা, Caedmon (first known poet in English) থেকে Wordsworth (poet of nature/childhood) পর্যন্ত, আর বাকিগুলো বই থেকে নিজে মিলিয়ে নিতে বলা হয়েছে। উপাধির প্রশ্নের জন্য এটিই সবচেয়ে কার্যকর পৃষ্ঠা।":
        "এক নজরে গুরুত্বপূর্ণ লেখকদের উপাধি, Caedmon (first known poet in English) থেকে Wordsworth (poet of nature/childhood) পর্যন্ত। ভালো করে শিখুন — উপাধির প্রশ্নের জন্য এগুলোই সবচেয়ে কাজের।",
    "উপাধির পর PDF pp.191-192-এ আরও গুরুত্বপূর্ণ তথ্য:":
        "এবার আরও গুরুত্বপূর্ণ তথ্য:",
    "আধুনিক উদ্ধৃতি দিয়ে শেষ:":
        "আধুনিক উদ্ধৃতি দিয়ে গুছিয়ে নিন:",
    # --- exam notes / confused / facts / timeline / flashcards ---
    "'Renaissance means—' is asked twice in Previous Questions: rebirth; the revival of learning.":
        "'Renaissance means—' has been asked twice in exams: rebirth; the revival of learning.",
    "'Who used the term metaphysical poet?' appears in Previous Questions (PDF p.61).":
        "'Who used the term metaphysical poet?' is a past exam question.",
    "'Restoration period refers to—1660' is a 37th BCS question in the book.":
        "'Restoration period refers to—1660' came in the 37th BCS exam.",
    "Scott bridges Sensibility and Romantic in this book; check chapter placement.":
        "Scott bridges Sensibility and Romantic — a handy link between the two ages.",
    "Book error to watch: Fabian Society '1833' (PDF p.115) conflicts with the standard 1884; answer per book in BCS-style sets, verify externally otherwise.":
        "Careful with one date: Fabian Society '1833' conflicts with the standard 1884 founding — check which year your exam expects.",
    "Drill this page as flashcards; epithets recur in every section.":
        "Drill these as flashcards; epithets come back in every exam.",
    "Book spelling 'Venerable Bade' on this page is a misprint for Bede.":
        "Watch the spelling: it is Venerable Bede (you may see 'Bade' — that is a misprint).",
    "Achilles, Helen, Iliad-theme questions appear in Modern Previous Questions.":
        "Achilles, Helen and Iliad-theme questions appear in Modern exam sets.",
    "Form definitions (elegy, soliloquy, refrain, melodrama) are direct Previous Questions.":
        "Form definitions (elegy, soliloquy, refrain, melodrama) come straight from past exams.",
    "'Wealthy miser' = paradox; 'open secret' = oxymoron: the book's own examples are the exam examples.":
        "'Wealthy miser' = paradox; 'open secret' = oxymoron: these classic examples are the ones examiners use.",
    "Founder of English prose = Alfred the Great, but Father of English prose in the epithet list = John Wycliffe (PDF p.190) — the book uses both labels for different men.":
        "Founder of English prose = Alfred the Great, but Father of English prose = John Wycliffe — two similar labels, two different men. Keep them apart!",
    "Age of Chaucer 1340-1400 vs Chaucer's life 1340-1400 in the book — the age is named from the man.":
        "Age of Chaucer 1340-1400 vs Chaucer's life 1340-1400 — the age is named from the man.",
    "Merchant of Venice = about a Jew; Othello = about a Moor. Previous Questions test exactly this swap.":
        "Merchant of Venice = about a Jew; Othello = about a Moor. Examiners love testing exactly this swap.",
    "Age of Reason is used for Sensibility in this book; check the options before answering from other books.":
        "Here Age of Reason means the Age of Sensibility — check the options carefully before you answer.",
    "Milton the epic poet vs Dryden the critic-poet of the same chapter.":
        "Milton the epic poet vs Dryden the critic-poet of the same age.",
    "Patriot (Browning) vs Patriotism (Sir Walter Scott) — the book itself warns of this pair (PDF p.118).":
        "Patriot (Browning) vs Patriotism (Sir Walter Scott) — a classic trap pair, so learn them together.",
    "Modern (1901-1939) vs Postmodern (1939-present): many chapter writers lived across both.":
        "Modern (1901-1939) vs Postmodern (1939-present): many writers lived across both.",
    "Modern ends 1939 in this book; writers like Eliot (Nobel 1948) cross the line.":
        "Modern ends in 1939 here; writers like Eliot (Nobel 1948) cross the line.",
    "Founder of English prose (Alfred) vs father of English prose (Wycliffe) — both in the same list.":
        "Founder of English prose (Alfred) vs father of English prose (Wycliffe) — learn the pair together.",
    "Father of history (Herodotus) vs father of knowledge (Socrates) vs father of Greek literature in book (Aeschylus).":
        "Father of history (Herodotus) vs father of knowledge (Socrates) vs father of Greek literature (Aeschylus).",
    "Venerable Bede (book spelling: 'Bade' on PDF p.190): Father of English learning.":
        "Venerable Bede: Father of English learning. (Careful: you may see the spelling 'Bade' — Bede is correct.)",
    "Beowulf is treated as the first specimen / first long poem in English (PDF p.15; Previous Questions PDF p.53).":
        "Beowulf is the first specimen / first long poem in English.",
    "The Canterbury Tales are told by Chaucer's pilgrims; a set question in Previous Questions (PDF p.53).":
        "The Canterbury Tales are told by Chaucer's pilgrims — a set exam question.",
    "Shares one chapter and one question section with Modern (PDF pp.138, 193).":
        "Learn Postmodern side by side with Modern — the writers overlap.",
    "Orhan Pamuk Nobel 2006 in the chapter list (PDF p.171).":
        "Orhan Pamuk won the Nobel in 2006.",
    "Onomatopoeia examples fill PDF pp.232-233 (baa, buzz, clang).":
        "Onomatopoeia examples to remember: baa, buzz, clang.",
    "Anaphora and Chiasmus are in the Top 35 list (PDF pp.217, 222).":
        "Anaphora and Chiasmus are both in the Top 35.",
    "Hyperbole, irony, litotes, pun, satire are Top 35 entries (PDF pp.224-242).":
        "Hyperbole, irony, litotes, pun and satire are all Top 35 figures.",
    "Sonnet, ode, elegy, lyric, ballad, limerick are Top 35 forms (PDF pp.220-246).":
        "Sonnet, ode, elegy, lyric, ballad and limerick are Top 35 forms.",
    "Blank verse, couplet, comedy are Top 35 entries (PDF pp.220-221).":
        "Blank verse, couplet and comedy are Top 35 forms too.",
    "Euphemism is asked by definition in Previous Questions (PDF p.209).":
        "Euphemism is asked by definition in exams.",
    "A mournful poem on death is an elegy (Previous Questions, PDF p.89).":
        "A mournful poem on death is an elegy — a direct exam definition.",
    "Plato's Academy (385 BC in book); Aristotle's Lyceum (PDF p.191).":
        "Plato founded the Academy (385 BC); Aristotle founded the Lyceum.",
    "Romantic Period: Golden Age of Lyric / Age of Revolution; slogan Art for Art's Sake in book.":
        "Romantic Period: Golden Age of Lyric / Age of Revolution; slogan Art for Art's Sake.",
    "Modernism is linked in the book to Ezra Pound's 'Make it new'.":
        "Modernism is linked to Ezra Pound's 'Make it new'.",
    "Nobel Prize in Literature began in 1901; first winner Sully Prudhomme (book spelling Prodhomme).":
        "Nobel Prize in Literature began in 1901; first winner Sully Prudhomme.",
    "First woman Nobel winner in literature: Selma Lagerlof (1909; year not stated in book).":
        "First woman Nobel winner in literature: Selma Lagerlof (1909).",
    "Book prints: 'In 1833, Fabian society was formed' — conflicts with standard 1884 founding.":
        "Careful: you may see 'In 1833, Fabian society was formed' — the standard founding year is 1884.",
    "'Man is the measure of all things' — Protagoras (book attribution).":
        "'Man is the measure of all things' — Protagoras.",
    "'Necessity is the mother of invention' — Plato (book attribution).":
        "'Necessity is the mother of invention' — Plato.",
    "City of Literature: Edinburgh (book, name in mojibake; English gloss given).":
        "City of Literature: Edinburgh.",
    "Catastrophe means the tragic end of dramatic events (book spelling Catastrophy).":
        "Catastrophe means the tragic end of dramatic events.",
    "Patriot is Browning's poem; Patriotism is Sir Walter Scott's — book warns not to confuse.":
        "Patriot is Browning's poem; Patriotism is Sir Walter Scott's — don't mix them up!",
    "1340-1400; Chaucer 1340-1400 in book.":
        "1340-1400; Chaucer himself lived 1340-1400.",
    "23 April 1564 (book).":
        "Born 23 April 1564.",
    "East India trade begins in book's account.":
        "East India trade begins.",
    "Democracy established in Britain (book).":
        "Democracy established in Britain.",
    "Book's dating; Plassey 23 June 1757.":
        "Plassey was fought on 23 June 1757.",
    "James Watt invented steam engine (book).":
        "James Watt invented the steam engine.",
    "Slaves declared free (book)":
        "Slaves declared free",
    "Book also prints Fabian Society formed 1833 — flagged as conflicting.":
        "Careful: the Fabian Society is sometimes dated 1833 here; the standard founding is 1884.",
    "East India Company rule ends (book).":
        "East India Company rule ends.",
    "First woman literature winner (year not stated in book; flagged).":
        "First woman literature winner — remember the year, 1909.",
    "Postmodern Period begins (book)":
        "Postmodern Period begins",
    "20 July 1969 first Moon landing in chapter.":
        "20 July 1969: first Moon landing.",
    "Canada; last in book's selected list.":
        "From Canada; a recent winner to remember.",
    "Julius Caesar; book's example of climax":
        "Julius Caesar — the classic example of climax",
    "'Justice delayed is justice denied' — attributed in book to whom?":
        "'Justice delayed is justice denied' — who said it?",
    "Gladstone (book quote)":
        "Gladstone",
    "'A good face is the best letter of recommendation' — whose saying in book?":
        "'A good face is the best letter of recommendation' — whose saying is this?",

    "Book: 'In 1833, Fabian society was formed' (PDF p.115) — flagged, see exam notes.":
        "Careful: you may see 'In 1833, Fabian society was formed' — the standard founding year is 1884.",
    "First winner Sully Prudhomme (book spelling Prodhomme); first woman Selma Lagerlof (PDF p.139).":
        "First winner Sully Prudhomme; first woman winner Selma Lagerlof (1909).",
    "Beowulf is the first long poem in English in the Previous Questions (PDF p.53).":
        "Beowulf is the first long poem in English — remember that pairing!",
    "Elizabethan-chapter writer": "Elizabethan writer",
    "Listed Elizabethan writer (PDF p.30).": "An Elizabethan writer to know.",
    "Romantic poet, died in Greece aged 36 in the book's note (PDF p.101).":
        "Romantic poet; he died in Greece aged 36.",
    "all appear in Previous Questions.": "are all exam favourites.",
    "The Age of Shakespeare is put at 1590-1616.":
        "The Age of Shakespeare runs 1590-1616.",
    "Virgil is given as an ancient Roman poet of that Augustan age.":
        "Virgil was an ancient Roman poet of that Augustan age.",
    "Writers arranged alphabetically A-Z (PDF p.140).":
        "Learn the modern writers A-Z — it makes the long list friendly.",
    # --- MCQ questions / reader pages: same fact, direct phrasing ---
    "According to most of the critics who is not a romantic poet?":
        "In the view of most critics, who is not a romantic poet?",
    "According to the writer of 'A Mother in Mannville' which of the following word best describes the character of Jerry-":
        "In 'A Mother in Mannville', which of the following words best describes the character of Jerry-",
    "According to Bede, the original Anglo-Saxon settlers came to":
        "Bede tells us the original Anglo-Saxon settlers came to",
    "36. According to most of the critics who is not a romantic poet?":
        "36. In the view of most critics, who is not a romantic poet?",
    "81. According to the writer of 'A Mother in Mannville' which of":
        "81. In 'A Mother in Mannville', which of",
    "Front matter omitted. Study content begins with the Table of Contents (PDF p.6).":
        "Welcome! Your lessons begin with the Table of Contents.",
}

# ------------------------------------------------------- regex rules
# (label, pattern, replacement) — applied in order, counted.
RULES = [
    ("previous-questions-paren", r"\s*\(Previous Questions,[^)]*\)", ""),
    ("pdf-page-ref", r"\s*\(PDF pp?\.[^)]*\)", ""),
    ("pdf-page-ref", r"\s*\(see [^)]*\)", ""),
    ("pdf-page-ref", r"\s+on PDF pp?\.\d+(?:-\d+)?", ""),
    ("pdf-page-ref", r"PDF pp?\.\d+(?:-\d+)?\s*", ""),
    ("previous-questions", r"Previous Questions", "past exam questions"),
    ("previous-questions-bn", r"past exam questions-এ", "পরীক্ষার প্রশ্নে"),
    ("source-book", r"[Tt]he source book's", "the"),
    ("source-book", r"[Tt]he source book", "we"),
    ("book-possessive", r"the book's", "the"),
    ("book-possessive", r"Book's", "The"),
    ("book-says", r"[Tt]he book (?:calls|names|notes|states|says|mentions|stresses|gives|links|places|divides|dates)\s+", ""),
    ("in-the-book", r"\s+in the book\b", ""),
    ("in-book", r"\s+in book\b", ""),
    ("chapter", r"[Tt]he chapter's", "The"),
    ("chapter", r"[Tt]he chapter", "this lesson"),
    ("chapter", r"\bchapter\b", "lesson"),
    ("epithet-list", r"\s+in the epithet list", ""),
    ("epithet-list", r"the epithet list calls him", "remember him as"),
    ("treated", r"is treated as", "is"),
    ("treated", r"[Ww]riters treated", "Writers to know"),
    ("treated", r"Comedies treated", "Comedies to know"),
    ("named-listed", r"Named among the important", "One of the important"),
    ("named-listed", r"Listed among (.+?) writers", r"A \1 writer to know"),
    ("az-list", r"\s+in (?:the )?A-Z list", ""),
    ("az-list", r"\s+in the lesson list", ""),
    ("bangla-handbook", r"হ্যান্ডবুকের", "এই পাঠের"),
    ("bangla-handbook", r"হ্যান্ডবুকে", "এই পাঠে"),
    ("bangla-handbook", r"হ্যান্ডবুক", "আমরা"),
    ("bangla-book", r"বইয়ের উদাহরণ", "ক্লাসিক উদাহরণ"),
    ("bangla-book", r"বইয়ের মতে\s*", ""),
    ("bangla-book", r"বইতে\s+", ""),
    ("bangla-book", r"বই থেকে\s+", ""),
    ("bangla-chapter", r"অধ্যায়ের", "এই পাঠের"),
    ("bangla-chapter", r"অধ্যায়ে", "এই পাঠে"),
    ("bangla-chapter", r"অধ্যায়", "পাঠ"),
    ("bangla-list", r"উপাধির তালিকায়\s*", "মনে রাখুন, "),
    ("tidy-space", r" {2,}", " "),
    ("tidy-punct", r"\s+([.,;:])", r"\1"),
    ("tidy-paren", r"\(\s+", "("),
    ("tidy-paren", r"\s+\)", ")"),
]
_COMPILED = [(label, re.compile(pat), repl) for label, pat, repl in RULES]

def clean(text, counts):
    if not isinstance(text, str) or not text:
        return text
    out = text
    for old, new in EXACT.items():
        if old in out:
            counts["spot-rewrite"] += out.count(old)
            out = out.replace(old, new)
    for label, pat, repl in _COMPILED:
        out, n = pat.subn(repl, out)
        if n:
            counts[label] += n
    # capitalise a sentence left lower-case by a removed attribution
    out = re.sub(r"(^|\n\n)([a-z])",
                 lambda m: m.group(1) + m.group(2).upper(), out)
    return out.strip() if "\n" not in out else out

# ------------------------------------------------------- MCQ explanations
_OPENERS = [
    "Yes — the answer is {a}.",
    "That's right: {a}.",
    "Good one to lock in: {a}.",
    "The answer you're looking for is {a}.",
    "Remember it like this: {a}.",
    "Exactly — {a}.",
]
_CLOSERS = [
    "This is a favourite exam point, so keep it ready.",
    "Say it once out loud and it'll stick.",
    "Trick to remember: pair the question with this answer and move on confidently.",
    "You'll be glad you know this one in the exam hall.",
    "Keep this pairing in mind — examiners love it.",
    "One quick revision later and this is yours.",
]
_CONNECT = "Connect it with the lesson on this topic and the fact will stay with you."

def friendly_explanation(mcq, index, counts):
    answer = mcq["options"][mcq["answer"]].strip().rstrip(".")
    old = mcq.get("explanation", "")
    linked = ("also mentions" in old) or (_CONNECT in old)
    text = _OPENERS[index % len(_OPENERS)].format(a=answer)
    text += " " + (_CONNECT if linked else _CLOSERS[index % len(_CLOSERS)])
    if text != old:
        counts["mcq-explanation"] += 1
    return text

_EXAM_PREFIX = ["Remember: ", "Exam tip: ", "Keep in mind: "]
_CONFUSED_PREFIX = ["Careful: ", "Don't mix up: ", "Watch out: "]

def _prefixed(items, prefixes, counts, label):
    out = []
    for i, item in enumerate(items):
        if item.startswith(tuple(prefixes)) or item.startswith("Careful with"):
            out.append(item)
        else:
            counts[label] += 1
            out.append(prefixes[i % len(prefixes)] + item)
    return out

# ------------------------------------------------------- main transform
def make_friendly(data):
    """Rewrite a content dict in place; return a Counter of replacements."""
    counts = collections.Counter()

    meta = data.get("meta", {})
    if meta.get("note") != META_NOTE:
        meta["note"] = META_NOTE
        counts["meta-note"] += 1

    for topic in data.get("topics", []):
        topic["period"] = {"PDF p.190": "Titles at a glance",
                           "PDF pp.191-192": "Quick facts"}.get(
                               topic.get("period"), topic.get("period"))
        for field in ("intro", "english", "bangla"):
            topic[field] = clean(topic[field], counts)
        topic["facts"] = [clean(f, counts) for f in topic["facts"]]
        for author in topic["authors"]:
            author["note"] = clean(author["note"], counts)
        topic["examNotes"] = _prefixed(
            [clean(n, counts) for n in topic["examNotes"]],
            _EXAM_PREFIX, counts, "exam-note-prefix")
        topic["confused"] = _prefixed(
            [clean(c, counts) for c in topic["confused"]],
            _CONFUSED_PREFIX, counts, "confused-prefix")
        if "verification" in topic:  # friendly key name + label
            topic["status"] = VERIFICATION_LABELS.get(
                topic.pop("verification"), "Ready to learn")
            counts["status-label"] += 1

    for i, mcq in enumerate(data.get("mcqs", [])):
        mcq["question"] = clean(mcq["question"], counts)
        mcq["explanation"] = friendly_explanation(mcq, i, counts)
        if mcq.get("source") != "Past exam question":
            mcq["source"] = "Past exam question"
            counts["mcq-source-label"] += 1

    for card in data.get("flashcards", []):
        card["front"] = clean(card["front"], counts)
        card["back"] = clean(card["back"], counts)

    for entry in data.get("timeline", []):
        entry["title"] = clean(entry["title"], counts)
        entry["detail"] = clean(entry["detail"], counts)

    for fact in data.get("facts", []):
        fact["text"] = clean(fact["text"], counts)
        if "verification" in fact:
            fact["status"] = VERIFICATION_LABELS.get(
                fact.pop("verification"), "Ready to learn")
            counts["status-label"] += 1

    # Reader pages are study text: only direct-phrasing fixes, nothing else.
    for page in data.get("pages", []):
        text = page["text"]
        for old, new in EXACT.items():
            if old in text and ("According" in old or "Front matter" in old):
                counts["reader-page"] += text.count(old)
                text = text.replace(old, new)
        page["text"] = text

    return counts

BANNED = ["source book", "the book mentions", "book states", "according to",
          "the pdf", "verification", "verified from", "externally",
          "mojibake", "handbook", "sharif"]

def banned_hits(data):
    blob = json.dumps(data, ensure_ascii=False).lower()
    return {term: blob.count(term) for term in BANNED if term in blob}

def main():
    with open(CONTENT, encoding="utf-8") as f:
        data = json.load(f)
    counts = make_friendly(data)
    with open(CONTENT, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, separators=(",", ":"))
    print("replacements:", dict(counts), "total:", sum(counts.values()))
    print("counts:", {k: len(data[k]) for k in
                      ("topics", "mcqs", "flashcards", "timeline", "facts", "pages")})
    hits = banned_hits(data)
    print("banned-term hits:", hits if hits else "none (clean)")

if __name__ == "__main__":
    main()

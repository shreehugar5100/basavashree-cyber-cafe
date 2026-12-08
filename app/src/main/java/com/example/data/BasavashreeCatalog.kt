package com.example.data

import com.example.model.AlertUrgency
import com.example.model.BusinessContactInfo
import com.example.model.DocumentRequirement
import com.example.model.JobScholarshipAlert
import com.example.model.LocalizedText
import com.example.model.ServiceCategory
import com.example.model.ServiceItem

object BasavashreeCatalog {

    val businessInfo = BusinessContactInfo(
        shopName = LocalizedText(
            en = "Basavashree Cyber Cafe",
            kn = "ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ"
        ),
        tagline = LocalizedText(
            en = "Your One-Stop Hub for Online Services, Exam Applications & Competitive Books",
            kn = "ಆನ್‌ಲೈನ್ ಸೇವೆಗಳು, ಪರೀಕ್ಷಾ ಅರ್ಜಿಗಳು ಮತ್ತು ಸ್ಪರ್ಧಾತ್ಮಕ ಪುಸ್ತಕಗಳ ವಿಶ್ವಾಸಾರ್ಹ ಕೇಂದ್ರ"
        ),
        founder = LocalizedText(
            en = "A.G. Hugar",
            kn = "ಎ.ಜಿ. ಹೂಗಾರ"
        ),
        managedBy = LocalizedText(
            en = "Devaraj Hugar & Shrishail Hugar",
            kn = "ದೇವರಾಜ್ ಹೂಗಾರ ಮತ್ತು ಶ್ರೀಶೈಲ್ ಹೂಗಾರ"
        ),
        address = LocalizedText(
            en = "Near S.K. Degree College, Opposite Trends Shopping Mall (Downside), Devara Hipparagi Road, Talikoti, Karnataka - 586214",
            kn = "ಎಸ್.ಕೆ. ಪದವಿ ಕಾಲೇಜು ಹತ್ತಿರ, ಟ್ರೆಂಡ್ಸ್ ಶಾಪಿಂಗ್ ಮಾಲ್ ಎದುರು (ಕೆಳಭಾಗ), ದೇವರ ಹಿಪ್ಪರಗಿ ರಸ್ತೆ, ತಾಳಿಕೋಟಿ, ಕರ್ನಾಟಕ - 586214"
        ),
        landmark = LocalizedText(
            en = "Opposite Trends Shopping Mall (Downside), Near S.K. Degree College",
            kn = "ಟ್ರೆಂಡ್ಸ್ ಶಾಪಿಂಗ್ ಮಾಲ್ ಎದುರು (ಕೆಳಭಾಗ), ಎಸ್.ಕೆ. ಪದವಿ ಕಾಲೇಜು ಹತ್ತಿರ"
        ),
        timings = LocalizedText(
            en = "8:00 AM – 10:00 PM (Open All Days)",
            kn = "ಬೆಳಿಗ್ಗೆ 8:00 – ರಾತ್ರಿ 10:00 (ಪ್ರತಿದಿನ ತೆರೆದಿರುತ್ತದೆ)"
        ),
        primaryPhoneDisplay = "+91 88848 96371",
        primaryPhoneRaw = "918884896371",
        secondaryPhoneDisplay = "+91 77956 73832",
        secondaryPhoneRaw = "917795673832",
        primaryEmail = "basavashreetlk@gmail.com",
        secondaryEmail = "shreehugar5100@gmail.com",
        mapsQuery = "Basavashree Cyber Cafe, Near S.K. Degree College, Opposite Trends Shopping Mall, Devara Hipparagi Road, Talikoti, Karnataka 586214"
    )

    val services: List<ServiceItem> = listOf(
        // 1. Government & e-Services
        ServiceItem(
            id = "seva_sindhu",
            category = ServiceCategory.GOVERNMENT_E_SERVICES,
            name = LocalizedText("Seva Sindhu Services", "ಸೇವಾ ಸಿಂಧು ಸೇವೆಗಳು"),
            shortDescription = LocalizedText(
                "Gruha Lakshmi, Gruha Jyothi, Shakti, Yuva Nidhi & Karnataka citizen services",
                "ಗೃಹ ಲಕ್ಷ್ಮಿ, ಗೃಹ ಜ್ಯೋತಿ, ಯುವ ನಿಧಿ ಮತ್ತು ಕರ್ನಾಟಕ ಸರ್ಕಾರದ ಇ-ಸೇವೆಗಳು"
            ),
            badge = LocalizedText("Most Requested", "ಹೆಚ್ಚು ಬೇಡಿಕೆ"),
            visitTip = LocalizedText(
                "Bring the mobile phone linked to your Aadhaar card for instant OTP verification.",
                "ತಕ್ಷಣದ OTP ಪರಿಶೀಲನೆಗಾಗಿ ಆಧಾರ್‌ಗೆ ಲಿಂಕ್ ಆದ ಮೊಬೈಲ್ ಫೋನ್ ತನ್ನಿ."
            ),
            isPopular = true,
            documents = listOf(
                DocumentRequirement("ss_1", LocalizedText("Aadhaar Card (Applicant & Family)", "ಆಧಾರ್ ಕಾರ್ಡ್ (ಅರ್ಜಿದಾರರು ಮತ್ತು ಕುಟುಂಬ)")),
                DocumentRequirement("ss_2", LocalizedText("Ration Card (BPL / APL / Antyodaya)", "ರೇಷನ್ ಕಾರ್ಡ್ (BPL / APL / ಅಂತ್ಯೋದಯ)")),
                DocumentRequirement("ss_3", LocalizedText("Aadhaar-linked Mobile Number for OTP", "OTP ಗಾಗಿ ಆಧಾರ್ ಲಿಂಕ್ ಆದ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ")),
                DocumentRequirement("ss_4", LocalizedText("Bank Passbook Copy (NPCI / DBT seeded)", "ಬ್ಯಾಂಕ್ ಪಾಸ್‌ಬುಕ್ ಪ್ರತಿ (DBT ಲಿಂಕ್ ಆದ)")),
                DocumentRequirement("ss_5", LocalizedText("Passport Size Photo / Electricity RR Number (if applicable)", "ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ / ವಿದ್ಯುತ್ RR ಸಂಖ್ಯೆ (ಅನ್ವಯಿಸಿದರೆ)"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "nadakacheri",
            category = ServiceCategory.GOVERNMENT_E_SERVICES,
            name = LocalizedText("Nadakacheri (Income & Caste)", "ನಾಡಕಚೇರಿ (ಆದಾಯ ಮತ್ತು ಜಾತಿ ಪ್ರಮಾಣಪತ್ರ)"),
            shortDescription = LocalizedText(
                "Income, Caste, Domicile/Residence, Non-Creamy Layer & Senior Citizen certificates",
                "ಆದಾಯ, ಜಾತಿ, ವಾಸಸ್ಥಳ, ನಾನ್-ಕ್ರೀಮಿ ಲೇಯರ್ ಮತ್ತು ಹಿರಿಯ ನಾಗರಿಕ ಪ್ರಮಾಣಪತ್ರಗಳು"
            ),
            badge = LocalizedText("RD Number Ready", "RD ನಂಬರ್ ಸೇವೆ"),
            visitTip = LocalizedText(
                "Bring previous RD certificate number if applying for renewal to speed up verification.",
                "ನವೀಕರಣವಾಗಿದ್ದರೆ ಹಳೆಯ RD ಪ್ರಮಾಣಪತ್ರದ ಸಂಖ್ಯೆಯನ್ನು ತಂದರೆ ಪ್ರಕ್ರಿಯೆ ವೇಗವಾಗುತ್ತದೆ."
            ),
            isPopular = true,
            documents = listOf(
                DocumentRequirement("nk_1", LocalizedText("Applicant's Aadhaar Card", "ಅರ್ಜಿದಾರರ ಆಧಾರ್ ಕಾರ್ಡ್")),
                DocumentRequirement("nk_2", LocalizedText("Parents' Aadhaar Card & Ration Card", "ತಂದೆ-ತಾಯಿಯ ಆಧಾರ್ ಕಾರ್ಡ್ ಮತ್ತು ರೇಷನ್ ಕಾರ್ಡ್")),
                DocumentRequirement("nk_3", LocalizedText("School TC / Marks Card showing Caste", "ಜಾತಿ ನಮೂದಿಸಿದ ಶಾಲಾ TC / ಅಂಕಪಟ್ಟಿ")),
                DocumentRequirement("nk_4", LocalizedText("2 Passport Size Photographs", "2 ಪಾಸ್‌ಪೋರ್ಟ್ ಅಳತೆಯ ಫೋಟೋಗಳು")),
                DocumentRequirement("nk_5", LocalizedText("Active Mobile Number & Old RD Certificate (if renewal)", "ಚಾಲ್ತಿಯಲ್ಲಿರುವ ಮೊಬೈಲ್ ನಂಬರ್ ಮತ್ತು ಹಳೆಯ RD ಪ್ರತಿ"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "bhoomi_rtc",
            category = ServiceCategory.GOVERNMENT_E_SERVICES,
            name = LocalizedText("Bhoomi RTC (Pahani) & Mutation", "ಭೂಮಿ ಪಹಣಿ (RTC) ಮತ್ತು ಮ್ಯುಟೇಷನ್"),
            shortDescription = LocalizedText(
                "Digitally signed RTC / Pahani prints, Mutation extracts (MR), Tippan & Aakarbandh",
                "ಡಿಜಿಟಲ್ ಸಹಿಯುಳ್ಳ ಪಹಣಿ (RTC), ಮ್ಯುಟೇಷನ್ (MR), ಟಿಪ್ಪಣಿ ಮತ್ತು ಆಕಾರಬಂದ್ ಪ್ರತಿಗಳು"
            ),
            visitTip = LocalizedText(
                "Have your Taluk, Hobli, Village name and Survey Number ready for instant printout.",
                "ತಕ್ಷಣದ ಪ್ರಿಂಟ್‌ಗಾಗಿ ತಾಲೂಕು, ಹೋಬಳಿ, ಗ್ರಾಮ ಮತ್ತು ಸರ್ವೆ ನಂಬರ್ ಮಾಹಿತಿ ತನ್ನಿ."
            ),
            documents = listOf(
                DocumentRequirement("br_1", LocalizedText("Village Name, Hobli & Taluk details", "ಗ್ರಾಮ, ಹೋಬಳಿ ಮತ್ತು ತಾಲೂಕು ವಿವರ")),
                DocumentRequirement("br_2", LocalizedText("Survey Number & Hissa Number", "ಸರ್ವೆ ನಂಬರ್ ಮತ್ತು ಹಿಸ್ಸಾ ಸಂಖ್ಯೆ")),
                DocumentRequirement("br_3", LocalizedText("Landowner's Full Name or Old RTC Copy", "ಭೂಮಾಲೀಕರ ಹೆಸರು ಅಥವಾ ಹಳೆಯ ಪಹಣಿ ಪ್ರತಿ"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "pan_card",
            category = ServiceCategory.GOVERNMENT_E_SERVICES,
            name = LocalizedText("PAN Card (New & Correction)", "ಪ್ಯಾನ್ ಕಾರ್ಡ್ (ಹೊಸದು ಮತ್ತು ತಿದ್ದುಪಡಿ)"),
            shortDescription = LocalizedText(
                "NSDL / UTIITSL New PAN application, Name/DOB correction, Reprint & Aadhaar-PAN linking",
                "ಹೊಸ ಪ್ಯಾನ್ ಅರ್ಜಿ, ಹೆಸರು/ಜನ್ಮ ದಿನಾಂಕ ತಿದ್ದುಪಡಿ, ರೀ-ಪ್ರಿಂಟ್ ಮತ್ತು ಆಧಾರ್-ಪ್ಯಾನ್ ಲಿಂಕ್"
            ),
            badge = LocalizedText("Fast e-PAN", "ತ್ವರಿತ ಇ-ಪ್ಯಾನ್"),
            visitTip = LocalizedText(
                "e-PAN arrives by email in 3–5 days; physical PVC card is delivered by post.",
                "3–5 ದಿನಗಳಲ್ಲಿ ಇ-ಪ್ಯಾನ್ ಇಮೇಲ್‌ಗೆ ಬರುತ್ತದೆ; ಮೂಲ ಕಾರ್ಡ್ ಅಂಚೆ ಮೂಲಕ ತಲುಪುತ್ತದೆ."
            ),
            isPopular = true,
            documents = listOf(
                DocumentRequirement("pan_1", LocalizedText("Aadhaar Card (with accurate DOB)", "ಆಧಾರ್ ಕಾರ್ಡ್ (ಸರಿಯಾದ ಜನ್ಮ ದಿನಾಂಕದೊಂದಿಗೆ)")),
                DocumentRequirement("pan_2", LocalizedText("2 Recent Passport Size Photos (White background)", "2 ಇತ್ತೀಚಿನ ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋಗಳು")),
                DocumentRequirement("pan_3", LocalizedText("Father's Name Proof (SSLC Marks Card / Voter ID)", "ತಂದೆಯ ಹೆಸರಿನ ದಾಖಲೆ (SSLC ಅಂಕಪಟ್ಟಿ / ವೋಟರ್ ಐಡಿ)")),
                DocumentRequirement("pan_4", LocalizedText("Active Mobile Number & Email ID", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ಮತ್ತು ಇಮೇಲ್ ಐಡಿ")),
                DocumentRequirement("pan_5", LocalizedText("Existing PAN Card copy (for Correction / Reprint)", "ಹಳೆಯ ಪ್ಯಾನ್ ಕಾರ್ಡ್ ಪ್ರತಿ (ತಿದ್ದುಪಡಿ / ರೀ-ಪ್ರಿಂಟ್‌ಗೆ)"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "kaveri_2",
            category = ServiceCategory.GOVERNMENT_E_SERVICES,
            name = LocalizedText("Kaveri 2.0 (EC & Property)", "ಕಾವೇರಿ 2.0 (EC ಮತ್ತು ಆಸ್ತಿ ನೋಂದಣಿ)"),
            shortDescription = LocalizedText(
                "Encumbrance Certificate (EC), Certified Deed Copies & Property registration slot booking",
                "ಋಣಭಾರ ಪ್ರಮಾಣಪತ್ರ (EC), ನೋಂದಾಯಿತ ದಸ್ತಾವೇಜು ಪ್ರತಿ ಮತ್ತು ಆಸ್ತಿ ನೋಂದಣಿ ಸ್ಲಾಟ್ ಬುಕಿಂಗ್"
            ),
            visitTip = LocalizedText(
                "EC search requires property boundaries, survey/site number, and search year range.",
                "EC ಗಾಗಿ ಆಸ್ತಿ ವಿವರ, ಸರ್ವೆ/ಸೈಟ್ ನಂಬರ್ ಮತ್ತು ಹುಡುಕಾಟದ ವರ್ಷಗಳ ಮಾಹಿತಿ ಅಗತ್ಯ."
            ),
            documents = listOf(
                DocumentRequirement("kv_1", LocalizedText("Sale Deed / Registration Document Number & Year", "ಕ್ರಯಪತ್ರ / ನೋಂದಣಿ ಸಂಖ್ಯೆ ಮತ್ತು ವರ್ಷ")),
                DocumentRequirement("kv_2", LocalizedText("Property Survey / Khata / Plot Number", "ಆಸ್ತಿ ಸರ್ವೆ / ಖಾತಾ / ಪ್ಲಾಟ್ ಸಂಖ್ಯೆ")),
                DocumentRequirement("kv_3", LocalizedText("Applicant's Aadhaar Card & Mobile Number", "ಅರ್ಜಿದಾರರ ಆಧಾರ್ ಕಾರ್ಡ್ ಮತ್ತು ಮೊಬೈಲ್ ಸಂಖ್ಯೆ")),
                DocumentRequirement("kv_4", LocalizedText("Sub-Registrar Office (SRO) Name", "ಉಪನೋಂದಣಾಧಿಕಾರಿ ಕಚೇರಿ (SRO) ಹೆಸರು"))
            )
        ),
        ServiceItem(
            id = "rti_online",
            category = ServiceCategory.GOVERNMENT_E_SERVICES,
            name = LocalizedText("RTI Online Filing", "ಆರ್‌ಟಿಐ (RTI) ಆನ್‌ಲೈನ್ ಅರ್ಜಿ"),
            shortDescription = LocalizedText(
                "Karnataka & Central Government Right to Information drafting, filing & first appeals",
                "ರಾಜ್ಯ ಮತ್ತು ಕೇಂದ್ರ ಸರ್ಕಾರದ ಮಾಹಿತಿ ಹಕ್ಕು (RTI) ಅರ್ಜಿ ಸಲ್ಲಿಕೆ ಮತ್ತು ಮೇಲ್ಮನವಿ"
            ),
            visitTip = LocalizedText(
                "BPL cardholders are exempt from the ₹10 government RTI application fee.",
                "BPL ಕಾರ್ಡ್ ಹೊಂದಿರುವವರಿಗೆ ₹10 ಸರ್ಕಾರಿ ಶುಲ್ಕದಿಂದ ವಿನಾಯಿತಿ ಇರುತ್ತದೆ."
            ),
            documents = listOf(
                DocumentRequirement("rti_1", LocalizedText("Applicant's Aadhaar / ID Proof", "ಅರ್ಜಿದಾರರ ಆಧಾರ್ / ಗುರುತಿನ ಚೀಟಿ")),
                DocumentRequirement("rti_2", LocalizedText("Department & Public Authority Details", "ಮಾಹಿತಿ ಕೇಳುವ ಇಲಾಖೆಯ ವಿವರ")),
                DocumentRequirement("rti_3", LocalizedText("Written List of Questions / Information Sought", "ಕೇಳಬೇಕಾದ ಪ್ರಶ್ನೆಗಳ / ಮಾಹಿತಿಯ ವಿವರ")),
                DocumentRequirement("rti_4", LocalizedText("BPL Ration Card (if claiming fee exemption)", "BPL ರೇಷನ್ ಕಾರ್ಡ್ (ಶುಲ್ಕ ವಿನಾಯಿತಿಗಾಗಿ)"), isMandatory = false)
            )
        ),

        // 2. Job & Exam Applications
        ServiceItem(
            id = "kpsc_exams",
            category = ServiceCategory.JOB_EXAM_APPLICATIONS,
            name = LocalizedText("KPSC (KAS, FDA, SDA, Group C)", "ಕೆಪಿಎಸ್‌ಸಿ (KAS, FDA, SDA, ಗ್ರೂಪ್-ಸಿ)"),
            shortDescription = LocalizedText(
                "One-Time Registration (OTR), profile updates, Group A/B/C applications & hall tickets",
                "OTR ನೋಂದಣಿ, ಪ್ರೊಫೈಲ್ ಅಪ್‌ಡೇಟ್, ಗ್ರೂಪ್ A/B/C ಅರ್ಜಿ ಸಲ್ಲಿಕೆ ಮತ್ತು ಹಾಲ್ ಟಿಕೆಟ್"
            ),
            badge = LocalizedText("Error-Free Filing", "ನಿಖರ ಅರ್ಜಿ ಸಲ್ಲಿಕೆ"),
            visitTip = LocalizedText(
                "Bring all reservation certificates (HK/371J, Rural, Kannada Medium, Caste/Income) with valid RD numbers.",
                "ಮೀಸಲಾತಿ ಪ್ರಮಾಣಪತ್ರಗಳು (371J, ಗ್ರಾಮೀಣ, ಕನ್ನಡ ಮಾಧ್ಯಮ, ಜಾತಿ/ಆದಾಯ) RD ನಂಬರ್ ಸಮೇತ ತನ್ನಿ."
            ),
            isPopular = true,
            documents = listOf(
                DocumentRequirement("kpsc_1", LocalizedText("SSLC, PUC & Degree / PG Marks Cards & Convocation", "SSLC, PUC ಮತ್ತು ಪದವಿ ಅಂಕಪಟ್ಟಿಗಳು")),
                DocumentRequirement("kpsc_2", LocalizedText("Aadhaar Card & Active Mobile + Email", "ಆಧಾರ್ ಕಾರ್ಡ್, ಮೊಬೈಲ್ ನಂಬರ್ ಮತ್ತು ಇಮೇಲ್")),
                DocumentRequirement("kpsc_3", LocalizedText("Recent Passport Photo & Signature on White Paper", "ಇತ್ತೀಚಿನ ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ ಮತ್ತು ಬಿಳಿ ಹಾಳೆಯಲ್ಲಿ ಸಹಿ")),
                DocumentRequirement("kpsc_4", LocalizedText("Valid Caste & Income Certificate (RD Number)", "ಮಾನ್ಯ ಜಾತಿ ಮತ್ತು ಆದಾಯ ಪ್ರಮಾಣಪತ್ರ (RD ಸಂಖ್ಯೆ)")),
                DocumentRequirement("kpsc_5", LocalizedText("Rural / Kannada Medium / 371J / PDP Certificates (if applicable)", "ಗ್ರಾಮೀಣ / ಕನ್ನಡ ಮಾಧ್ಯಮ / 371J / ಯೋಜನಾ ನಿರಾಶ್ರಿತ ಪ್ರಮಾಣಪತ್ರ"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "karnataka_police",
            category = ServiceCategory.JOB_EXAM_APPLICATIONS,
            name = LocalizedText("Karnataka Police (PSI, PC, KSRP)", "ಕರ್ನಾಟಕ ಪೊಲೀಸ್ (PSI, PC, KSRP)"),
            shortDescription = LocalizedText(
                "Civil, CAR/DAR, KSRP Constable & PSI recruitment applications with compliant photo/thumb scans",
                "ಸಿವಿಲ್, CAR/DAR, KSRP ಕಾನ್‌ಸ್ಟೇಬಲ್ ಮತ್ತು PSI ನೇಮಕಾತಿ ಅರ್ಜಿ ಸಲ್ಲಿಕೆ"
            ),
            visitTip = LocalizedText(
                "Police applications require strict photo dimensions, signature & left thumb impression — handled on-site!",
                "ಪೊಲೀಸ್ ಅರ್ಜಿಗೆ ನಿಖರ ಫೋಟೋ ಅಳತೆ, ಸಹಿ ಮತ್ತು ಎಡ ಹೆಬ್ಬೆರಳಿನ ಗುರುತು ನಮ್ಮಲ್ಲೇ ಸ್ಕ್ಯಾನ್ ಮಾಡಲಾಗುತ್ತದೆ."
            ),
            documents = listOf(
                DocumentRequirement("kp_1", LocalizedText("SSLC & PUC / Degree Marks Cards", "SSLC ಮತ್ತು PUC / ಪದವಿ ಅಂಕಪಟ್ಟಿಗಳು")),
                DocumentRequirement("kp_2", LocalizedText("Aadhaar Card & Passport Size Photo", "ಆಧಾರ್ ಕಾರ್ಡ್ ಮತ್ತು ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ")),
                DocumentRequirement("kp_3", LocalizedText("Caste, Income & Reservation Certificates", "ಜಾತಿ, ಆದಾಯ ಮತ್ತು ಮೀಸಲಾತಿ ಪ್ರಮಾಣಪತ್ರಗಳು")),
                DocumentRequirement("kp_4", LocalizedText("Candidate Signature & Left Thumb Impression (taken at shop)", "ಅಭ್ಯರ್ಥಿಯ ಸಹಿ ಮತ್ತು ಎಡ ಹೆಬ್ಬೆರಳಿನ ಗುರುತು"))
            )
        ),
        ServiceItem(
            id = "banking_exams",
            category = ServiceCategory.JOB_EXAM_APPLICATIONS,
            name = LocalizedText("Banking (IBPS, SBI, RRB)", "ಬ್ಯಾಂಕಿಂಗ್ (IBPS, SBI, RRB)"),
            shortDescription = LocalizedText(
                "IBPS PO/Clerk, SBI PO/Clerk, Gramin Bank (RRB) applications & handwritten declaration scan",
                "IBPS, SBI, ಗ್ರಾಮೀಣ ಬ್ಯಾಂಕ್ (RRB) ಅರ್ಜಿಗಳು ಮತ್ತು ಕೈಬರಹದ ಘೋಷಣೆ ಸ್ಕ್ಯಾನ್"
            ),
            visitTip = LocalizedText(
                "Handwritten declaration & left thumb impression are formatted to exact IBPS pixel specifications.",
                "IBPS ನಿಯಮದಂತೆ ಕೈಬರಹದ ಘೋಷಣೆ ಮತ್ತು ಹೆಬ್ಬೆರಳಿನ ಗುರುತನ್ನು ಸರಿಯಾದ ಅಳತೆಯಲ್ಲಿ ಅಪ್‌ಲೋಡ್ ಮಾಡಲಾಗುತ್ತದೆ."
            ),
            documents = listOf(
                DocumentRequirement("bk_1", LocalizedText("Degree Marks Card & Passing Date Details", "ಪದವಿ ಅಂಕಪಟ್ಟಿ ಮತ್ತು ಉತ್ತೀರ್ಣ ದಿನಾಂಕ")),
                DocumentRequirement("bk_2", LocalizedText("Aadhaar Card / PAN / Voter ID", "ಆಧಾರ್ ಕಾರ್ಡ್ / ಪ್ಯಾನ್ / ವೋಟರ್ ಐಡಿ")),
                DocumentRequirement("bk_3", LocalizedText("Passport Photo, Signature & Left Thumb Impression", "ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ, ಸಹಿ ಮತ್ತು ಹೆಬ್ಬೆರಳಿನ ಗುರುತು")),
                DocumentRequirement("bk_4", LocalizedText("Handwritten Declaration (written at centre)", "ಕೈಬರಹದ ಘೋಷಣೆ (ಕೇಂದ್ರದಲ್ಲಿ ಬರೆಯಬಹುದು)")),
                DocumentRequirement("bk_5", LocalizedText("Caste / EWS / PwBD Certificate (Central Format)", "ಕೇಂದ್ರ ಸರ್ಕಾರದ ಮಾದರಿಯ ಜಾತಿ / EWS ಪ್ರಮಾಣಪತ್ರ"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "ssc_exams",
            category = ServiceCategory.JOB_EXAM_APPLICATIONS,
            name = LocalizedText("SSC (CGL, CHSL, GD, MTS)", "ಎಸ್‌ಎಸ್‌ಸಿ (CGL, CHSL, GD, MTS)"),
            shortDescription = LocalizedText(
                "New SSC OTR registration, live photo capture, application submission & admit card download",
                "ಹೊಸ SSC OTR ನೋಂದಣಿ, ಲೈವ್ ಫೋಟೋ ಕ್ಯಾಪ್ಚರ್, ಅರ್ಜಿ ಸಲ್ಲಿಕೆ ಮತ್ತು ಪ್ರವೇಶ ಪತ್ರ"
            ),
            visitTip = LocalizedText(
                "SSC requires live webcam photo capture without spectacles or cap — candidate visit recommended.",
                "SSC ಗೆ ಕನ್ನಡಕ/ಟೋಪಿ ಇಲ್ಲದೆ ಲೈವ್ ಫೋಟೋ ಅಗತ್ಯವಿರುವುದರಿಂದ ಅಭ್ಯರ್ಥಿ ಖುದ್ದಾಗಿ ಬರುವುದು ಉತ್ತಮ."
            ),
            documents = listOf(
                DocumentRequirement("ssc_1", LocalizedText("10th (SSLC) Marks Card (for exact Name & DOB)", "SSLC ಅಂಕಪಟ್ಟಿ (ನಿಖರ ಹೆಸರು ಮತ್ತು ಜನ್ಮ ದಿನಾಂಕಕ್ಕಾಗಿ)")),
                DocumentRequirement("ssc_2", LocalizedText("12th / Degree Qualification Details", "PUC / ಪದವಿ ವಿದ್ಯಾರ್ಹತೆ ವಿವರ")),
                DocumentRequirement("ssc_3", LocalizedText("Aadhaar Card, Mobile Number & Email ID", "ಆಧಾರ್ ಕಾರ್ಡ್, ಮೊಬೈಲ್ ನಂಬರ್ ಮತ್ತು ಇಮೇಲ್")),
                DocumentRequirement("ssc_4", LocalizedText("Central Caste / EWS Certificate (if applicable)", "ಕೇಂದ್ರ ಜಾತಿ / EWS ಪ್ರಮಾಣಪತ್ರ (ಅನ್ವಯಿಸಿದರೆ)"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "kea_cet",
            category = ServiceCategory.JOB_EXAM_APPLICATIONS,
            name = LocalizedText("KEA (KCET, NEET, PGCET, Jobs)", "ಕೆಇಎ (KCET, NEET, PGCET, ನೇಮಕಾತಿ)"),
            shortDescription = LocalizedText(
                "KCET / UGCET registration, Option Entry, Document Verification slips & KEA direct recruitments",
                "KCET ನೋಂದಣಿ, ಆಪ್ಷನ್ ಎಂಟ್ರಿ, ದಾಖಲೆ ಪರಿಶೀಲನೆ ಸ್ಲಿಪ್ ಮತ್ತು KEA ಉದ್ಯೋಗ ಅರ್ಜಿಗಳು"
            ),
            visitTip = LocalizedText(
                "Bring SATS number and 7-year Study Certificate signed by BEO/DDPI for KCET verification.",
                "KCET ಗಾಗಿ SATS ನಂಬರ್ ಮತ್ತು 7 ವರ್ಷದ ವ್ಯಾಸಂಗ ಪ್ರಮಾಣಪತ್ರವನ್ನು ತರಲು ಮರೆಯದಿರಿ."
            ),
            documents = listOf(
                DocumentRequirement("kea_1", LocalizedText("SSLC & 2nd PUC Hall Ticket / Marks Card + SATS ID", "SSLC ಮತ್ತು PUC ಅಂಕಪಟ್ಟಿ + SATS ಸಂಖ್ಯೆ")),
                DocumentRequirement("kea_2", LocalizedText("7-Year Study Certificate (1st to 12th Std)", "7 ವರ್ಷದ ವ್ಯಾಸಂಗ ಪ್ರಮಾಣಪತ್ರ")),
                DocumentRequirement("kea_3", LocalizedText("Valid Caste & Income Certificate (RD Number)", "ಮಾನ್ಯ ಜಾತಿ ಮತ್ತು ಆದಾಯ ಪ್ರಮಾಣಪತ್ರ (RD ಸಂಖ್ಯೆ)")),
                DocumentRequirement("kea_4", LocalizedText("Aadhaar Card, Photo & Parents' Signature", "ಆಧಾರ್ ಕಾರ್ಡ್, ಫೋಟೋ ಮತ್ತು ಪೋಷಕರ ಸಹಿ"))
            )
        ),

        // 3. Student Scholarships
        ServiceItem(
            id = "ssp_scholarship",
            category = ServiceCategory.STUDENT_SCHOLARSHIPS,
            name = LocalizedText("SSP Scholarship (Pre & Post-Matric)", "ಎಸ್‌ಎಸ್‌ಪಿ (SSP) ವಿದ್ಯಾರ್ಥಿವೇತನ"),
            shortDescription = LocalizedText(
                "Karnataka State Scholarship Portal account creation, e-Attestation, fresh & renewal applications",
                "ಕರ್ನಾಟಕ ರಾಜ್ಯ ವಿದ್ಯಾರ್ಥಿವೇತನ ಪೋರ್ಟಲ್ ಖಾತೆ, ಇ-ಅಟೆಸ್ಟೇಷನ್, ಹೊಸ ಮತ್ತು ನವೀಕರಣ ಅರ್ಜಿ"
            ),
            badge = LocalizedText("High Demand", "ಅತಿ ಹೆಚ್ಚು ಬೇಡಿಕೆ"),
            visitTip = LocalizedText(
                "Ensure your bank account is NPCI / Aadhaar seeded so scholarship funds credit directly without failure.",
                "ಹಣ ನೇರವಾಗಿ ಜಮೆಯಾಗಲು ಬ್ಯಾಂಕ್ ಖಾತೆಗೆ ಆಧಾರ್ NPCI ಸೀಡಿಂಗ್ ಆಗಿರುವುದನ್ನು ಖಚಿತಪಡಿಸಿಕೊಳ್ಳಿ."
            ),
            isPopular = true,
            documents = listOf(
                DocumentRequirement("ssp_1", LocalizedText("Student & Parents' Aadhaar Cards", "ವಿದ್ಯಾರ್ಥಿ ಮತ್ತು ತಂದೆ-ತಾಯಿಯ ಆಧಾರ್ ಕಾರ್ಡ್")),
                DocumentRequirement("ssp_2", LocalizedText("Valid Caste & Income Certificate (RD Number)", "ಮಾನ್ಯ ಜಾತಿ ಮತ್ತು ಆದಾಯ ಪ್ರಮಾಣಪತ್ರ (RD ಸಂಖ್ಯೆ)")),
                DocumentRequirement("ssp_3", LocalizedText("SATS ID / College Registration / UUCMS Number", "SATS ಐಡಿ / ಕಾಲೇಜು ನೋಂದಣಿ / UUCMS ಸಂಖ್ಯೆ")),
                DocumentRequirement("ssp_4", LocalizedText("Previous Year Marks Card & Fee Receipt", "ಹಿಂದಿನ ವರ್ಷದ ಅಂಕಪಟ್ಟಿ ಮತ್ತು ಶುಲ್ಕ ರಸೀದಿ")),
                DocumentRequirement("ssp_5", LocalizedText("Aadhaar-linked Mobile Number & Bank Passbook", "ಆಧಾರ್ ಲಿಂಕ್ ಆದ ಮೊಬೈಲ್ ಮತ್ತು ಬ್ಯಾಂಕ್ ಪಾಸ್‌ಬುಕ್")),
                DocumentRequirement("ssp_6", LocalizedText("Hostel / Bonafide / e-Attestation ID (if applicable)", "ಹಾಸ್ಟೆಲ್ / ಬೊನಾಫೈಡ್ / ಇ-ಅಟೆಸ್ಟೇಷನ್ ಐಡಿ"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "nsp_scholarship",
            category = ServiceCategory.STUDENT_SCHOLARSHIPS,
            name = LocalizedText("NSP Scholarship (Central Govt)", "ಎನ್‌ಎಸ್‌ಪಿ (NSP) ರಾಷ್ಟ್ರೀಯ ವಿದ್ಯಾರ್ಥಿವೇತನ"),
            shortDescription = LocalizedText(
                "National Scholarship Portal OTR, Face Auth guidance, Minority, Merit-cum-Means & NMMS schemes",
                "ರಾಷ್ಟ್ರೀಯ ವಿದ್ಯಾರ್ಥಿವೇತನ OTR, ಅಲ್ಪಸಂಖ್ಯಾತ, ಮೆರಿಟ್-ಕಮ್-ಮೀನ್ಸ್ ಮತ್ತು NMMS ಅರ್ಜಿಗಳು"
            ),
            visitTip = LocalizedText(
                "OTR (One-Time Registration) via Aadhaar face authentication is required before fresh NSP submission.",
                "ಹೊಸ NSP ಅರ್ಜಿಗೆ ಆಧಾರ್ ಫೇಸ್ ಅಥೆಂಟಿಕೇಶನ್ ಮೂಲಕ OTR ನೋಂದಣಿ ಕಡ್ಡಾಯವಾಗಿದೆ."
            ),
            documents = listOf(
                DocumentRequirement("nsp_1", LocalizedText("Student Aadhaar Card & Mobile for OTR", "OTR ಗಾಗಿ ವಿದ್ಯಾರ್ಥಿಯ ಆಧಾರ್ ಕಾರ್ಡ್ ಮತ್ತು ಮೊಬೈಲ್")),
                DocumentRequirement("nsp_2", LocalizedText("Bonafide Student Certificate (Institute signed)", "ಕಾಲೇಜು ದೃಢೀಕರಿಸಿದ ಬೊನಾಫೈಡ್ ಪ್ರಮಾಣಪತ್ರ")),
                DocumentRequirement("nsp_3", LocalizedText("Previous Exam Marks Card & Fee Receipt", "ಹಿಂದಿನ ಪರೀಕ್ಷಾ ಅಂಕಪಟ್ಟಿ ಮತ್ತು ಶುಲ್ಕ ರಸೀದಿ")),
                DocumentRequirement("nsp_4", LocalizedText("Income, Caste & Domicile Certificates", "ಆದಾಯ, ಜಾತಿ ಮತ್ತು ವಾಸಸ್ಥಳ ಪ್ರಮಾಣಪತ್ರಗಳು")),
                DocumentRequirement("nsp_5", LocalizedText("Student Bank Passbook (Aadhaar Seeded)", "ವಿದ್ಯಾರ್ಥಿಯ ಬ್ಯಾಂಕ್ ಪಾಸ್‌ಬುಕ್ (ಆಧಾರ್ ಲಿಂಕ್)"))
            )
        ),
        ServiceItem(
            id = "vidyasiri_hostel",
            category = ServiceCategory.STUDENT_SCHOLARSHIPS,
            name = LocalizedText("Vidyasiri & Hostel Admission", "ವಿದ್ಯಾಸಿರಿ ಮತ್ತು ಹಾಸ್ಟೆಲ್ ಪ್ರವೇಶ ಅರ್ಜಿ"),
            shortDescription = LocalizedText(
                "BCM / Social Welfare / Minority Hostel admission and Vidyasiri food & accommodation allowance",
                "ಬಿಸಿಎಂ / ಸಮಾಜ ಕಲ್ಯಾಣ / ಅಲ್ಪಸಂಖ್ಯಾತ ಹಾಸ್ಟೆಲ್ ಪ್ರವೇಶ ಮತ್ತು ವಿದ್ಯಾಸಿರಿ ಭತ್ಯೆ ಅರ್ಜಿ"
            ),
            visitTip = LocalizedText(
                "Apply early after college admission receipt is generated to avoid seat cutoff.",
                "ಕಾಲೇಜು ಪ್ರವೇಶ ರಸೀದಿ ಸಿಕ್ಕ ತಕ್ಷಣ ಅರ್ಜಿ ಸಲ್ಲಿಸಿದರೆ ಸೀಟು ಸಿಗುವ ಸಾಧ್ಯತೆ ಹೆಚ್ಚು."
            ),
            documents = listOf(
                DocumentRequirement("vh_1", LocalizedText("Student Aadhaar Card & Passport Photo", "ವಿದ್ಯಾರ್ಥಿಯ ಆಧಾರ್ ಕಾರ್ಡ್ ಮತ್ತು ಫೋಟೋ")),
                DocumentRequirement("vh_2", LocalizedText("Caste, Income & Domicile Certificates (RD)", "ಜಾತಿ, ಆದಾಯ ಮತ್ತು ವಾಸಸ್ಥಳ ಪ್ರಮಾಣಪತ್ರ (RD)")),
                DocumentRequirement("vh_3", LocalizedText("Previous Marks Card & Current Admission Receipt", "ಹಿಂದಿನ ಅಂಕಪಟ್ಟಿ ಮತ್ತು ಪ್ರಸ್ತುತ ಪ್ರವೇಶ ರಸೀದಿ")),
                DocumentRequirement("vh_4", LocalizedText("Distance / Residence Proof (Village to College)", "ಗ್ರಾಮದಿಂದ ಕಾಲೇಜಿಗೆ ಇರುವ ದೂರದ ವಿವರ"))
            )
        ),

        // 4. Book Stall & Stationery
        ServiceItem(
            id = "competitive_books",
            category = ServiceCategory.BOOK_STALL_STATIONERY,
            name = LocalizedText("Competitive Exam Books", "ಸ್ಪರ್ಧಾತ್ಮಕ ಪರೀಕ್ಷಾ ಪುಸ್ತಕಗಳು"),
            shortDescription = LocalizedText(
                "Latest editions for KAS, FDA, SDA, PSI, Police Constable, PDO, TET, Banking & SSC in Kannada & English",
                "KAS, FDA, SDA, PSI, PC, PDO, TET, ಬ್ಯಾಂಕಿಂಗ್ ಮತ್ತು SSC ಕನ್ನಡ ಹಾಗೂ ಇಂಗ್ಲಿಷ್ ಪುಸ್ತಕಗಳು"
            ),
            badge = LocalizedText("Latest Editions", "ಹೊಸ ಆವೃತ್ತಿಗಳು"),
            visitTip = LocalizedText(
                "Message us on WhatsApp with the book title or author to check instant stock availability before visiting!",
                "ಬರುವ ಮುನ್ನ ಪುಸ್ತಕದ ಹೆಸರನ್ನು ವಾಟ್ಸಾಪ್‌ನಲ್ಲಿ ಕಳುಹಿಸಿ ಸ್ಟಾಕ್ ಇದೆಯೇ ಎಂದು ತಿಳಿಯಬಹುದು."
            ),
            isPopular = true,
            documents = listOf(
                DocumentRequirement("cb_1", LocalizedText("Exam Name (e.g., KPSC, PSI, PC, PDO, TET, SSC)", "ಪರೀಕ್ಷೆಯ ಹೆಸರು (KPSC, PSI, PC, PDO, TET, SSC)")),
                DocumentRequirement("cb_2", LocalizedText("Preferred Medium (Kannada / English)", "ಆದ್ಯತೆಯ ಮಾಧ್ಯಮ (ಕನ್ನಡ / ಇಂಗ್ಲಿಷ್)")),
                DocumentRequirement("cb_3", LocalizedText("Author / Publication Name (if specific)", "ಲೇಖಕರು / ಪ್ರಕಾಶಕರ ಹೆಸರು (ನಿರ್ದಿಷ್ಟವಾಗಿದ್ದರೆ)"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "study_materials",
            category = ServiceCategory.BOOK_STALL_STATIONERY,
            name = LocalizedText("Degree, PUC & Current Affairs", "ಪದವಿ, PUC ಮತ್ತು ಪ್ರಚಲಿತ ಘಟನೆಗಳು"),
            shortDescription = LocalizedText(
                "BA/BSc/BCom/BCA guides, solved question banks, monthly current affairs magazines & NCERT sets",
                "BA/BSc/BCom/BCA ಗೈಡ್‌ಗಳು, ಪ್ರಶ್ನೆಪತ್ರಿಕೆ ಕೋಶ, ಮಾಸಿಕ ಪ್ರಚಲಿತ ಘಟನೆಗಳು ಮತ್ತು NCERT"
            ),
            visitTip = LocalizedText(
                "Special bulk discounts available for S.K. Degree College students and study groups.",
                "ಎಸ್.ಕೆ. ಪದವಿ ಕಾಲೇಜು ವಿದ್ಯಾರ್ಥಿಗಳು ಮತ್ತು ಗುಂಪು ಖರೀದಿಗೆ ವಿಶೇಷ ರಿಯಾಯಿತಿ ಲಭ್ಯ."
            ),
            documents = listOf(
                DocumentRequirement("sm_1", LocalizedText("Course, Semester & University / Board Name", "ಕೋರ್ಸ್, ಸೆಮಿಸ್ಟರ್ ಮತ್ತು ವಿಶ್ವವಿದ್ಯಾಲಯದ ಹೆಸರು")),
                DocumentRequirement("sm_2", LocalizedText("Subject List / Syllabus Copy", "ವಿಷಯಗಳ ಪಟ್ಟಿ / ಪಠ್ಯಕ್ರಮದ ಪ್ರತಿ"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "office_stationery",
            category = ServiceCategory.BOOK_STALL_STATIONERY,
            name = LocalizedText("Office & College Stationery", "ಕಚೇರಿ ಮತ್ತು ಕಾಲೇಜು ಸ್ಟೇಷನರಿ"),
            shortDescription = LocalizedText(
                "Notebooks, project files, exam pads, pens, registers, spiral binding & bulk office supplies",
                "ನೋಟ್‌ಬುಕ್ಸ್, ಪ್ರಾಜೆಕ್ಟ್ ಫೈಲ್‌ಗಳು, ಪೆನ್, ರಿಜಿಸ್ಟರ್, ಸ್ಪೈರಲ್ ಬೈಂಡಿಂಗ್ ಮತ್ತು ಕಚೇರಿ ಸಾಮಗ್ರಿ"
            ),
            visitTip = LocalizedText(
                "We also prepare complete college project report printing + spiral/hard binding in one stop.",
                "ಕಾಲೇಜು ಪ್ರಾಜೆಕ್ಟ್ ರಿಪೋರ್ಟ್ ಪ್ರಿಂಟಿಂಗ್ ಮತ್ತು ಬೈಂಡಿಂಗ್ ಕೂಡ ಒಂದೇ ಸ್ಥಳದಲ್ಲಿ ಮಾಡಿಕೊಡಲಾಗುತ್ತದೆ."
            ),
            documents = listOf(
                DocumentRequirement("os_1", LocalizedText("Item List & Quantity (for office / school orders)", "ಅಗತ್ಯವಿರುವ ಸಾಮಗ್ರಿಗಳ ಪಟ್ಟಿ ಮತ್ತು ಪ್ರಮಾಣ")),
                DocumentRequirement("os_2", LocalizedText("Institution / Office Billing Details (if GST/bill needed)", "ಕಚೇರಿ ಬಿಲ್ಲಿಂಗ್ ವಿವರಗಳು (ಬಿಲ್ ಅಗತ್ಯವಿದ್ದರೆ)"), isMandatory = false)
            )
        ),

        // 5. Computer Training
        ServiceItem(
            id = "ms_office",
            category = ServiceCategory.COMPUTER_TRAINING,
            name = LocalizedText("MS Office & Kannada Nudi/Baraha", "ಎಂಎಸ್ ಆಫೀಸ್ ಮತ್ತು ಕನ್ನಡ ನುಡಿ/ಬರಹ"),
            shortDescription = LocalizedText(
                "Practical hands-on training in Word, Excel, PowerPoint, Internet, Email & Kannada typing",
                "ವರ್ಡ್, ಎಕ್ಸೆಲ್, ಪವರ್‌ಪಾಯಿಂಟ್, ಇಂಟರ್ನೆಟ್ ಮತ್ತು ಕನ್ನಡ ಟೈಪಿಂಗ್ ಪ್ರಾಯೋಗಿಕ ತರಬೇತಿ"
            ),
            badge = LocalizedText("Certified Course", "ಪ್ರಮಾಣೀಕೃತ ಕೋರ್ಸ್"),
            visitTip = LocalizedText(
                "Flexible morning, afternoon & evening batches ideal for school/college students.",
                "ಶಾಲಾ-ಕಾಲೇಜು ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ ಅನುಕೂಲವಾಗುವಂತೆ ಬೆಳಿಗ್ಗೆ, ಮಧ್ಯಾಹ್ನ ಮತ್ತು ಸಂಜೆ ಬ್ಯಾಚ್‌ಗಳಿವೆ."
            ),
            documents = listOf(
                DocumentRequirement("mo_1", LocalizedText("Student Aadhaar Card Copy", "ವಿದ್ಯಾರ್ಥಿಯ ಆಧಾರ್ ಕಾರ್ಡ್ ಪ್ರತಿ")),
                DocumentRequirement("mo_2", LocalizedText("2 Passport Size Photographs", "2 ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋಗಳು")),
                DocumentRequirement("mo_3", LocalizedText("SSLC / Recent Marks Card Copy", "SSLC / ಇತ್ತೀಚಿನ ಅಂಕಪಟ್ಟಿ ಪ್ರತಿ"))
            )
        ),
        ServiceItem(
            id = "tally_gst",
            category = ServiceCategory.COMPUTER_TRAINING,
            name = LocalizedText("Tally Prime with GST", "ಟ್ಯಾಲಿ ಪ್ರೈಮ್ ಮತ್ತು ಜಿಎಸ್‌ಟಿ (GST)"),
            shortDescription = LocalizedText(
                "Complete accounting, inventory, voucher entry, GST billing, e-Way bill & GSTR return filing",
                "ಸಂಪೂರ್ಣ ಅಕೌಂಟಿಂಗ್, ಇನ್ವೆಂಟರಿ, ಜಿಎಸ್‌ಟಿ ಬಿಲ್ಲಿಂಗ್, ಇ-ವೇ ಬಿಲ್ ಮತ್ತು ರಿಟರ್ನ್ಸ್ ತರಬೇತಿ"
            ),
            badge = LocalizedText("Job Ready", "ಉದ್ಯೋಗ ಆಧಾರಿತ"),
            visitTip = LocalizedText(
                "Highly recommended for B.Com, BBA, PUC Commerce students and local business owners.",
                "B.Com, BBA, ವಾಣಿಜ್ಯ ವಿದ್ಯಾರ್ಥಿಗಳು ಮತ್ತು ವ್ಯಾಪಾರಸ್ಥರಿಗೆ ಅತ್ಯಂತ ಉಪಯುಕ್ತ ಕೋರ್ಸ್."
            ),
            isPopular = true,
            documents = listOf(
                DocumentRequirement("tg_1", LocalizedText("Aadhaar Card Copy", "ಆಧಾರ್ ಕಾರ್ಡ್ ಪ್ರತಿ")),
                DocumentRequirement("tg_2", LocalizedText("2 Passport Size Photographs", "2 ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋಗಳು")),
                DocumentRequirement("tg_3", LocalizedText("PUC / Degree Marks Card Copy", "PUC / ಪದವಿ ಅಂಕಪಟ್ಟಿ ಪ್ರತಿ"))
            )
        ),
        ServiceItem(
            id = "graphic_web",
            category = ServiceCategory.COMPUTER_TRAINING,
            name = LocalizedText("Graphic & Web Designing", "ಗ್ರಾಫಿಕ್ ಮತ್ತು ವೆಬ್ ಡಿಸೈನಿಂಗ್"),
            shortDescription = LocalizedText(
                "Photoshop, CorelDRAW, Canva Pro workflows, HTML5, CSS3 & responsive website creation",
                "ಫೋಟೋಶಾಪ್, ಕೋರಲ್‌ಡ್ರಾ, HTML5, CSS3 ಮತ್ತು ಆಧುನಿಕ ವೆಬ್‌ಸೈಟ್ ವಿನ್ಯಾಸ ತರಬೇತಿ"
            ),
            visitTip = LocalizedText(
                "Includes real-world poster, logo, ID card, and portfolio website projects.",
                "ನೈಜ ಪೋಸ್ಟರ್, ಲೋಗೋ, ಐಡಿ ಕಾರ್ಡ್ ಮತ್ತು ವೆಬ್‌ಸೈಟ್ ಪ್ರಾಜೆಕ್ಟ್‌ಗಳೊಂದಿಗೆ ಪ್ರಾಯೋಗಿಕ ಕಲಿಕೆ."
            ),
            documents = listOf(
                DocumentRequirement("gw_1", LocalizedText("Aadhaar Card Copy", "ಆಧಾರ್ ಕಾರ್ಡ್ ಪ್ರತಿ")),
                DocumentRequirement("gw_2", LocalizedText("2 Passport Size Photographs", "2 ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋಗಳು")),
                DocumentRequirement("gw_3", LocalizedText("Latest Qualification Marks Card Copy", "ಇತ್ತೀಚಿನ ವಿದ್ಯಾರ್ಹತೆ ಅಂಕಪಟ್ಟಿ ಪ್ರತಿ"))
            )
        ),
        ServiceItem(
            id = "programming_courses",
            category = ServiceCategory.COMPUTER_TRAINING,
            name = LocalizedText("Programming: C, C++ & Python", "ಪ್ರೋಗ್ರಾಮಿಂಗ್: C, C++ ಮತ್ತು Python"),
            shortDescription = LocalizedText(
                "Logic building, OOP concepts, Python scripting & college lab exam preparation for BCA/BSc/PUC",
                "C, C++ ಮತ್ತು Python ಕೋಡಿಂಗ್, OOP ಪರಿಕಲ್ಪನೆಗಳು ಮತ್ತು ಕಾಲೇಜು ಲ್ಯಾಬ್ ಪರೀಕ್ಷಾ ಸಿದ್ಧತೆ"
            ),
            visitTip = LocalizedText(
                "One-on-one lab practice on dedicated systems with printed notes included.",
                "ಪ್ರತಿಯೊಬ್ಬ ವಿದ್ಯಾರ್ಥಿಗೂ ಪ್ರತ್ಯೇಕ ಕಂಪ್ಯೂಟರ್ ಅಭ್ಯಾಸ ಮತ್ತು ಮುದ್ರಿತ ನೋಟ್ಸ್ ಲಭ್ಯ."
            ),
            documents = listOf(
                DocumentRequirement("pc_1", LocalizedText("Student Aadhaar Card Copy", "ವಿದ್ಯಾರ್ಥಿಯ ಆಧಾರ್ ಕಾರ್ಡ್ ಪ್ರತಿ")),
                DocumentRequirement("pc_2", LocalizedText("2 Passport Size Photographs", "2 ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋಗಳು")),
                DocumentRequirement("pc_3", LocalizedText("College ID / Marks Card Copy", "ಕಾಲೇಜು ಐಡಿ / ಅಂಕಪಟ್ಟಿ ಪ್ರತಿ"))
            )
        ),

        // 6. Printing & Design
        ServiceItem(
            id = "pvc_rfid_id",
            category = ServiceCategory.PRINTING_DESIGN,
            name = LocalizedText("PVC & RFID Smart ID Cards", "ಪಿವಿಸಿ ಮತ್ತು RFID ಸ್ಮಾರ್ಟ್ ಐಡಿ ಕಾರ್ಡ್"),
            shortDescription = LocalizedText(
                "School/College student IDs, staff RFID badges, Aadhaar/Voter PVC cards with lanyards",
                "ಶಾಲಾ-ಕಾಲೇಜು ವಿದ್ಯಾರ್ಥಿ ಐಡಿ, ಸಿಬ್ಬಂದಿ RFID ಕಾರ್ಡ್, ಆಧಾರ್/ವೋಟರ್ ಪಿವಿಸಿ ಕಾರ್ಡ್"
            ),
            badge = LocalizedText("Bulk Orders", "ಬಲ್ಕ್ ಆರ್ಡರ್ ಲಭ್ಯ"),
            visitTip = LocalizedText(
                "Institutions can send student Excel sheets & photos via WhatsApp/Email for fast bulk delivery.",
                "ಶಾಲಾ-ಕಾಲೇಜುಗಳು ವಿದ್ಯಾರ್ಥಿಗಳ ವಿವರ ಮತ್ತು ಫೋಟೋಗಳನ್ನು ವಾಟ್ಸಾಪ್/ಇಮೇಲ್ ಮೂಲಕ ಕಳುಹಿಸಬಹುದು."
            ),
            documents = listOf(
                DocumentRequirement("id_1", LocalizedText("Passport Size Photo (Soft copy or print)", "ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ (ಸಾಫ್ಟ್ ಕಾಪಿ ಅಥವಾ ಪ್ರಿಂಟ್)")),
                DocumentRequirement("id_2", LocalizedText("Full Details (Name, Class/Designation, Blood Group, Phone)", "ಪೂರ್ಣ ವಿವರ (ಹೆಸರು, ತರಗತಿ/ಹುದ್ದೆ, ರಕ್ತದ ಗುಂಪು, ಫೋನ್)")),
                DocumentRequirement("id_3", LocalizedText("School / Institution Logo & Principal Signature (for bulk)", "ಶಾಲೆ / ಸಂಸ್ಥೆಯ ಲೋಗೋ ಮತ್ತು ಸಹಿ (ಬಲ್ಕ್ ಆರ್ಡರ್‌ಗೆ)"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "flex_banners",
            category = ServiceCategory.PRINTING_DESIGN,
            name = LocalizedText("Flex Banners & Shop Boards", "ಫ್ಲೆಕ್ಸ್ ಬ್ಯಾನರ್ ಮತ್ತು ಅಂಗಡಿ ಬೋರ್ಡ್"),
            shortDescription = LocalizedText(
                "High-resolution custom Kannada/English flex banners, birthday/event boards & shop signages",
                "ಆಕರ್ಷಕ ಕನ್ನಡ/ಇಂಗ್ಲಿಷ್ ಫ್ಲೆಕ್ಸ್ ಬ್ಯಾನರ್, ಹುಟ್ಟುಹಬ್ಬ/ಕಾರ್ಯಕ್ರಮ ಬ್ಯಾನರ್ ಮತ್ತು ಅಂಗಡಿ ಬೋರ್ಡ್"
            ),
            visitTip = LocalizedText(
                "Share your design matter and high-quality photos on WhatsApp for quick proof preview before printing.",
                "ಪ್ರಿಂಟ್ ಮಾಡುವ ಮುನ್ನ ವಿನ್ಯಾಸ ಪರಿಶೀಲಿಸಲು ವಿವರ ಮತ್ತು ಫೋಟೋಗಳನ್ನು ವಾಟ್ಸಾಪ್‌ನಲ್ಲಿ ಕಳುಹಿಸಿ."
            ),
            documents = listOf(
                DocumentRequirement("fx_1", LocalizedText("Banner Size (Width × Height in Feet)", "ಬ್ಯಾನರ್ ಅಳತೆ (ಅಗಲ × ಎತ್ತರ ಅಡಿಗಳಲ್ಲಿ)")),
                DocumentRequirement("fx_2", LocalizedText("Text Matter in Kannada / English", "ಕನ್ನಡ / ಇಂಗ್ಲಿಷ್ ಮ್ಯಾಟರ್ (ಬರಹ)")),
                DocumentRequirement("fx_3", LocalizedText("High-Resolution Photos / Business Logo", "ಉತ್ತಮ ಗುಣಮಟ್ಟದ ಫೋಟೋಗಳು / ಲೋಗೋ"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "visiting_invitations",
            category = ServiceCategory.PRINTING_DESIGN,
            name = LocalizedText("Visiting Cards & Invitations", "ವಿಸಿಟಿಂಗ್ ಕಾರ್ಡ್ ಮತ್ತು ಆಮಂತ್ರಣ ಪತ್ರಿಕೆ"),
            shortDescription = LocalizedText(
                "Matte/Glossy visiting cards, wedding cards, housewarming invitations, pamphlets & letterheads",
                "ವಿಸಿಟಿಂಗ್ ಕಾರ್ಡ್, ಲಗ್ನ ಪತ್ರಿಕೆ, ಗೃಹಪ್ರವೇಶ ಆಮಂತ್ರಣ, ಕರಪತ್ರ ಮತ್ತು ಲೆಟರ್‌ಹೆಡ್"
            ),
            visitTip = LocalizedText(
                "Both traditional Kannada wedding designs and modern minimal templates available.",
                "ಸಾಂಪ್ರದಾಯಿಕ ಕನ್ನಡ ವಿನ್ಯಾಸಗಳು ಮತ್ತು ಆಧುನಿಕ ಮಾದರಿಯ ಕಾರ್ಡ್‌ಗಳು ಲಭ್ಯವಿವೆ."
            ),
            documents = listOf(
                DocumentRequirement("vi_1", LocalizedText("Complete Event / Business Matter & Contact Numbers", "ಸಂಪೂರ್ಣ ಕಾರ್ಯಕ್ರಮ / ವ್ಯಾಪಾರದ ವಿವರ ಮತ್ತು ಫೋನ್ ನಂಬರ್")),
                DocumentRequirement("vi_2", LocalizedText("Quantity & Paper Finish Preference (Matte / Glossy)", "ಕಾರ್ಡ್‌ಗಳ ಸಂಖ್ಯೆ ಮತ್ತು ಪೇಪರ್ ಆಯ್ಕೆ")),
                DocumentRequirement("vi_3", LocalizedText("Logo / Deity Graphic Preference", "ಲೋಗೋ / ದೇವರ ಚಿತ್ರದ ಆಯ್ಕೆ"), isMandatory = false)
            )
        ),
        ServiceItem(
            id = "color_printing",
            category = ServiceCategory.PRINTING_DESIGN,
            name = LocalizedText("Color Printing, Scan & Lamination", "ಕಲರ್ ಪ್ರಿಂಟಿಂಗ್, ಸ್ಕ್ಯಾನ್ ಮತ್ತು ಲ್ಯಾಮಿನೇಷನ್"),
            shortDescription = LocalizedText(
                "HD laser color/B&W printing, urgent passport photos, document scanning, PDF merge & lamination",
                "HD ಕಲರ್/ಕಪ್ಪು-ಬಿಳುಪು ಪ್ರಿಂಟ್, ತುರ್ತು ಪಾಸ್‌ಪೋರ್ಟ್ ಫೋಟೋ, ಸ್ಕ್ಯಾನ್ ಮತ್ತು ಲ್ಯಾಮಿನೇಷನ್"
            ),
            visitTip = LocalizedText(
                "Send PDF/Word files directly to our WhatsApp or Email to skip the wait and collect instantly!",
                "ಕಾಯುವಿಕೆ ತಪ್ಪಿಸಲು PDF/Word ಫೈಲ್‌ಗಳನ್ನು ನೇರವಾಗಿ ನಮ್ಮ ವಾಟ್ಸಾಪ್ ಅಥವಾ ಇಮೇಲ್‌ಗೆ ಕಳುಹಿಸಿ."
            ),
            documents = listOf(
                DocumentRequirement("cp_1", LocalizedText("PDF / Word / Image File via WhatsApp, Email or Pen Drive", "ವಾಟ್ಸಾಪ್, ಇಮೇಲ್ ಅಥವಾ ಪೆನ್‌ಡ್ರೈವ್ ಮೂಲಕ ಫೈಲ್")),
                DocumentRequirement("cp_2", LocalizedText("Paper Size & Copy Count (A4 / A3 / Photo Glossy)", "ಪೇಪರ್ ಅಳತೆ ಮತ್ತು ಪ್ರತಿಗಳ ಸಂಖ್ಯೆ"))
            )
        )
    )

    val alerts: List<JobScholarshipAlert> = listOf(
        JobScholarshipAlert(
            id = "alert_ssp_2026",
            title = LocalizedText(
                "SSP Post-Matric Scholarship 2026–27",
                "ಎಸ್‌ಎಸ್‌ಪಿ (SSP) ಮೆಟ್ರಿಕ್ ನಂತರದ ವಿದ್ಯಾರ್ಥಿವೇತನ 2026–27"
            ),
            department = LocalizedText(
                "Social Welfare, Backward Classes & Tribal Welfare Dept., Karnataka",
                "ಸಮಾಜ ಕಲ್ಯಾಣ, ಹಿಂದುಳಿದ ವರ್ಗಗಳ ಮತ್ತು ಪರಿಶಿಷ್ಟ ಪಂಗಡಗಳ ಇಲಾಖೆ"
            ),
            categoryTag = LocalizedText("Scholarship", "ವಿದ್ಯಾರ್ಥಿವೇತನ"),
            deadlineLabel = LocalizedText("Closing: 31 Dec 2026", "ಕೊನೆಯ ದಿನಾಂಕ: 31 ಡಿಸೆಂ 2026"),
            eligibility = LocalizedText(
                "PUC, Degree, PG, Diploma & Engineering students (SC/ST/OBC/Minority). Complete e-Attestation & Aadhaar NPCI seeding.",
                "PUC, ಪದವಿ, ಸ್ನಾತಕೋತ್ತರ, ಡಿಪ್ಲೊಮಾ ವಿದ್ಯಾರ್ಥಿಗಳು. ಇ-ಅಟೆಸ್ಟೇಷನ್ ಮತ್ತು ಬ್ಯಾಂಕ್ ಆಧಾರ್ ಸೀಡಿಂಗ್ ಕಡ್ಡಾಯ."
            ),
            urgency = AlertUrgency.CLOSING_SOON,
            linkedServiceId = "ssp_scholarship"
        ),
        JobScholarshipAlert(
            id = "alert_kpsc_group_c",
            title = LocalizedText(
                "KPSC Group C & FDA / SDA Recruitment Desk",
                "ಕೆಪಿಎಸ್‌ಸಿ ಗ್ರೂಪ್-ಸಿ ಮತ್ತು FDA / SDA ನೇಮಕಾತಿ ಅರ್ಜಿ"
            ),
            department = LocalizedText(
                "Karnataka Public Service Commission (KPSC)",
                "ಕರ್ನಾಟಕ ಲೋಕಸೇವಾ ಆಯೋಗ (KPSC)"
            ),
            categoryTag = LocalizedText("Govt Job", "ಸರ್ಕಾರಿ ಉದ್ಯೋಗ"),
            deadlineLabel = LocalizedText("Active: Dec 2026 Cycle", "ಚಾಲ್ತಿಯಲ್ಲಿದೆ: ಡಿಸೆಂ 2026"),
            eligibility = LocalizedText(
                "Graduates & Diploma holders. Keep OTR profile updated with valid RD Caste/Income & 371J certificates.",
                "ಪದವೀಧರರು ಮತ್ತು ಡಿಪ್ಲೊಮಾ ಅಭ್ಯರ್ಥಿಗಳು. ಮಾನ್ಯ RD ಜಾತಿ/ಆದಾಯ ಮತ್ತು 371J ದಾಖಲೆಗಳೊಂದಿಗೆ OTR ಸಿದ್ಧಪಡಿಸಿ."
            ),
            urgency = AlertUrgency.OPEN_NOW,
            linkedServiceId = "kpsc_exams"
        ),
        JobScholarshipAlert(
            id = "alert_nsp_renewal",
            title = LocalizedText(
                "NSP Central Scholarship & OTR Verification",
                "ಎನ್‌ಎಸ್‌ಪಿ (NSP) ಕೇಂದ್ರ ವಿದ್ಯಾರ್ಥಿವೇತನ ಮತ್ತು OTR ಪರಿಶೀಲನೆ"
            ),
            department = LocalizedText(
                "National Scholarship Portal (Govt. of India)",
                "ರಾಷ್ಟ್ರೀಯ ವಿದ್ಯಾರ್ಥಿವೇತನ ಪೋರ್ಟಲ್ (ಭಾರತ ಸರ್ಕಾರ)"
            ),
            categoryTag = LocalizedText("Scholarship", "ವಿದ್ಯಾರ್ಥಿವೇತನ"),
            deadlineLabel = LocalizedText("Closing: 20 Dec 2026", "ಕೊನೆಯ ದಿನಾಂಕ: 20 ಡಿಸೆಂ 2026"),
            eligibility = LocalizedText(
                "Fresh & Renewal applicants for Central Sector, NMMS & Minority schemes. Mandatory OTR Face Auth check.",
                "ಸೆಂಟ್ರಲ್ ಸೆಕ್ಟರ್, NMMS ಮತ್ತು ಅಲ್ಪಸಂಖ್ಯಾತ ವಿದ್ಯಾರ್ಥಿವೇತನದ ಹೊಸ ಮತ್ತು ನವೀಕರಣ ಅರ್ಜಿಗಳು."
            ),
            urgency = AlertUrgency.CLOSING_SOON,
            linkedServiceId = "nsp_scholarship"
        ),
        JobScholarshipAlert(
            id = "alert_police_constable",
            title = LocalizedText(
                "Karnataka State Police (PC / KSRP / PSI) Updates",
                "ಕರ್ನಾಟಕ ರಾಜ್ಯ ಪೊಲೀಸ್ (PC / KSRP / PSI) ಅರ್ಜಿ ಸಿದ್ಧತೆ"
            ),
            department = LocalizedText(
                "Karnataka State Police Recruitment Board",
                "ಕರ್ನಾಟಕ ರಾಜ್ಯ ಪೊಲೀಸ್ ನೇಮಕಾತಿ ಮಂಡಳಿ"
            ),
            categoryTag = LocalizedText("Police Job", "ಪೊಲೀಸ್ ಉದ್ಯೋಗ"),
            deadlineLabel = LocalizedText("Registration Open", "ನೋಂದಣಿ ತೆರೆದಿದೆ"),
            eligibility = LocalizedText(
                "PUC / Degree candidates. Walk in for compliant photo, signature, thumb scan & latest Police exam guidebooks.",
                "PUC / ಪದವಿ ಅಭ್ಯರ್ಥಿಗಳು. ನಿಖರ ಫೋಟೋ, ಸಹಿ ಸ್ಕ್ಯಾನ್ ಮತ್ತು ಹೊಸ ಪೊಲೀಸ್ ಪರೀಕ್ಷಾ ಪುಸ್ತಕಗಳು ಲಭ್ಯ."
            ),
            urgency = AlertUrgency.OPEN_NOW,
            linkedServiceId = "karnataka_police"
        ),
        JobScholarshipAlert(
            id = "alert_ssc_gd",
            title = LocalizedText(
                "SSC GD Constable & CHSL Application Assistance",
                "ಎಸ್‌ಎಸ್‌ಸಿ (SSC) GD ಕಾನ್‌ಸ್ಟೇಬಲ್ ಮತ್ತು CHSL ಅರ್ಜಿ"
            ),
            department = LocalizedText(
                "Staff Selection Commission (SSC)",
                "ಸಿಬ್ಬಂದಿ ನೇಮಕಾತಿ ಆಯೋಗ (SSC)"
            ),
            categoryTag = LocalizedText("Central Job", "ಕೇಂದ್ರ ಉದ್ಯೋಗ"),
            deadlineLabel = LocalizedText("Ongoing Intake", "ಅರ್ಜಿ ಸ್ವೀಕಾರ ಚಾಲ್ತಿ"),
            eligibility = LocalizedText(
                "10th (SSLC) & 12th (PUC) pass candidates. Live webcam photo capture & instant OTR setup at centre.",
                "SSLC ಮತ್ತು PUC ಉತ್ತೀರ್ಣ ಅಭ್ಯರ್ಥಿಗಳು. ಕೇಂದ್ರದಲ್ಲಿ ಲೈವ್ ಫೋಟೋ ಮತ್ತು OTR ಸೌಲಭ್ಯ ಲಭ್ಯ."
            ),
            urgency = AlertUrgency.OPEN_NOW,
            linkedServiceId = "ssc_exams"
        ),
        JobScholarshipAlert(
            id = "alert_kea_2027",
            title = LocalizedText(
                "KEA UGCET / KCET 2027 Document Readiness",
                "ಕೆಇಎ (KEA) KCET 2027 ದಾಖಲೆ ಸಿದ್ಧತಾ ಶಿಬಿರ"
            ),
            department = LocalizedText(
                "Karnataka Examinations Authority (KEA)",
                "ಕರ್ನಾಟಕ ಪರೀಕ್ಷಾ ಪ್ರಾಧಿಕಾರ (KEA)"
            ),
            categoryTag = LocalizedText("Entrance Exam", "ಪ್ರವೇಶ ಪರೀಕ್ಷೆ"),
            deadlineLabel = LocalizedText("Starts: Jan 2027", "ಪ್ರಾರಂಭ: ಜನವರಿ 2027"),
            eligibility = LocalizedText(
                "2nd PUC Science students: apply now for Caste/Income RD renewal & 7-year Study Certificate before portal opens.",
                "ದ್ವಿತೀಯ PUC ವಿಜ್ಞಾನ ವಿದ್ಯಾರ್ಥಿಗಳು ಪೋರ್ಟಲ್ ತೆರೆಯುವ ಮುನ್ನ ಜಾತಿ/ಆದಾಯ RD ನವೀಕರಣ ಮಾಡಿಸಿಕೊಳ್ಳಿ."
            ),
            urgency = AlertUrgency.UPCOMING,
            linkedServiceId = "kea_cet"
        )
    )

    fun serviceById(id: String): ServiceItem? = services.firstOrNull { it.id == id }
}

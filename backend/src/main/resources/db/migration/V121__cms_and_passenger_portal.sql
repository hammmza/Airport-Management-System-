-- =====================================================================
-- V121 - Passenger Portal Role, CMS Tables, and Verified Initial Content
-- =====================================================================

-- 1. Passenger Portal role & permission (strictly isolated from staff modules)
INSERT INTO permission_app (code, libelle, module)
VALUES ('PASSENGER_PORTAL', 'Accéder à son espace passager personnel', 'PASSENGER_PORTAL')
ON CONFLICT (code) DO NOTHING;

INSERT INTO permission_app (code, libelle, module)
VALUES ('CMS_GERER', 'Gérer le contenu public du site DJE Airport', 'ADMINISTRATION')
ON CONFLICT (code) DO NOTHING;

INSERT INTO role (code, libelle)
VALUES ('PASSENGER', 'Passager (Espace personnel)')
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id FROM role r, permission_app p
WHERE r.code = 'PASSENGER' AND p.code = 'PASSENGER_PORTAL'
  AND NOT EXISTS (SELECT 1 FROM role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id);

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id FROM role r, permission_app p
WHERE r.code IN ('ADMIN', 'SUPER_ADMIN') AND p.code = 'CMS_GERER'
  AND NOT EXISTS (SELECT 1 FROM role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id);

-- 2. CMS Content Blocks (multilingual key/locale)
CREATE TABLE IF NOT EXISTS cms_content_block (
    id BIGSERIAL PRIMARY KEY,
    section_key VARCHAR(80) NOT NULL,
    locale VARCHAR(5) NOT NULL,
    title VARCHAR(200) NOT NULL,
    subtitle VARCHAR(400),
    body TEXT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_cms_block_key_locale UNIQUE (section_key, locale)
);

-- 3. CMS FAQ Items
CREATE TABLE IF NOT EXISTS cms_faq_item (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(40) NOT NULL,
    locale VARCHAR(5) NOT NULL,
    question VARCHAR(300) NOT NULL,
    answer TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 4. CMS Curated Media Gallery (Airport vs Destination strictly separated)
CREATE TABLE IF NOT EXISTS cms_media_item (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(20) NOT NULL CHECK (category IN ('AIRPORT', 'DESTINATION')),
    title_fr VARCHAR(160) NOT NULL,
    title_en VARCHAR(160) NOT NULL,
    title_ar VARCHAR(160) NOT NULL,
    caption_fr VARCHAR(320),
    caption_en VARCHAR(320),
    caption_ar VARCHAR(320),
    image_url VARCHAR(255) NOT NULL,
    source_attribution VARCHAR(255) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 5. Seed Initial CMS Content
INSERT INTO cms_content_block (section_key, locale, title, subtitle, body) VALUES
('HERO', 'fr', 'Votre porte d’entrée vers Djerba.', 'Aéroport International de Djerba–Zarzis (DJE / DTTJ) · Mellita, Djerba', 'Plateforme numérique de l’Aéroport International de Djerba–Zarzis présentant les horaires des vols, les services du terminal et le guide d’accès à Djerba.'),
('HERO', 'en', 'Your Gateway to Djerba.', 'Djerba–Zarzis International Airport (DJE / DTTJ) · Mellita, Djerba', 'Digital platform for Djerba–Zarzis International Airport featuring flight schedules, terminal facilities, and island access guidance.'),
('HERO', 'ar', 'بوابتك إلى جربة.', 'مطار جربة جرجيس الدولي (DJE / DTTJ) · مليتة، جربة', 'المنصة الرقمية لمطار جربة جرجيس الدولي لمتابعة الرحلات وخدمات المحطة ودليل الوصول إلى جزيرة جربة.'),
('CONTACT_INFO', 'fr', 'Contacts de l’aéroport DJE', 'Aéroport International de Djerba–Zarzis, 4120 Mellita, Djerba, Tunisie', 'Téléphone aéroport : +216 75 650 233 · Fax : +216 75 650 585 · Situé à environ 9 km à l’ouest de Houmt Souk.'),
('CONTACT_INFO', 'en', 'DJE Airport Contacts', 'Djerba–Zarzis International Airport, 4120 Mellita, Djerba, Tunisia', 'Airport telephone: +216 75 650 233 · Fax: +216 75 650 585 · Located approx. 9 km west of Houmt Souk.'),
('CONTACT_INFO', 'ar', 'معلومات الاتصال بمطار جربة', 'مطار جربة جرجيس الدولي، 4120 مليتة، جربة، تونس', 'هاتف المطار: 233 650 75 216+ · الفاكس: 585 650 75 216+ · يقع على بعد 9 كم غرب حومة السوق.')
ON CONFLICT (section_key, locale) DO NOTHING;

INSERT INTO cms_faq_item (category, locale, question, answer, sort_order, active) VALUES
('ACCESS', 'fr', 'Où se situe l’aéroport de Djerba–Zarzis ?', 'L’aéroport est situé à Mellita (code postal 4120), à environ 9 km à l’ouest de Houmt Souk sur l’île de Djerba.', 1, TRUE),
('TRANSPORT', 'fr', 'Quels moyens de transport sont disponibles à l’arrivée ?', 'Des taxis officiels stationnent devant le hall Arrivées. Des comptoirs de location de voitures et des navettes hôtelières sont également présents au terminal.', 2, TRUE),
('SERVICES', 'fr', 'Y a-t-il des bureaux de change et des distributeurs (DAB) ?', 'Oui, des bureaux de change et des distributeurs automatiques de billets sont disponibles dans le hall du terminal.', 3, TRUE),
('BOOKING', 'fr', 'Comment retrouver ou gérer ma réservation ?', 'Utilisez votre code de réservation à 6 caractères et votre adresse email dans la rubrique « Gérer ma réservation » ou connectez-vous à votre Espace Passager.', 4, TRUE),
('ACCESS', 'en', 'Where is Djerba–Zarzis Airport located?', 'The airport is located in Mellita (4120), approximately 9 km west of Houmt Souk on Djerba Island.', 1, TRUE),
('TRANSPORT', 'en', 'What transport options are available at Arrivals?', 'Official metered taxis wait outside the Arrivals hall. Car rental desks and pre-booked resort shuttles also operate at the terminal.', 2, TRUE),
('BOOKING', 'en', 'How can I retrieve or manage my booking?', 'Use your 6-character booking reference and email address under Manage Booking, or sign in to the Passenger Portal.', 3, TRUE),
('ACCESS', 'ar', 'أين يقع مطار جربة جرجيس الدولي؟', 'يقع المطار في منطقة مليتة (4120)، على بعد حوالي 9 كم غرب حومة السوق بجزيرة جربة.', 1, TRUE),
('BOOKING', 'ar', 'كيف يمكنني استرجاع حجزي أو إدارته؟', 'يمكنك إدخال مرجع الحجز المكون من 6 أحرف وبريدك الإلكتروني في صفحة إدارة الحجز أو الدخول إلى فضاء المسافر.', 2, TRUE);

INSERT INTO cms_media_item (category, title_fr, title_en, title_ar, caption_fr, caption_en, caption_ar, image_url, source_attribution, sort_order, active) VALUES
('AIRPORT', 'Aérogare Djerba–Zarzis (DJE)', 'Djerba–Zarzis Terminal Exterior', 'مبنى مطار جربة جرجيس', 'Façade de l’aérogare passagers de Djerba–Zarzis.', 'Exterior view of Djerba–Zarzis International Airport terminal.', 'الواجهة الخارجية لمحطة المسافرين بمطار جربة جرجيس.', '/images/verified/dje-airport-terminal.jpg', 'Wikimedia Commons (CC BY-SA)', 1, TRUE),
('AIRPORT', 'Aire de trafic et opérations DJE', 'DJE Airport Apron & Aircraft', 'ساحة الطائرات بمطار جربة', 'Appareils et opérations au sol sur le tarmac de Djerba–Zarzis.', 'Aircraft and ground operations on the Djerba–Zarzis apron.', 'طائرات وعمليات أرضية على مدرج مطار جربة جرجيس.', '/images/verified/dje-airport-apron.jpg', 'Wikimedia Commons (CC BY-SA)', 2, TRUE),
('DESTINATION', 'L’île de Djerba vue de l’espace', 'Djerba Island from Space', 'جزيرة جربة من الفضاء', 'Vue satellitaire authentique de l’île de Djerba et du golfe de Gabès.', 'Authentic NASA satellite view of Djerba Island, Tunisia.', 'صورة فضائية حقيقية لجزيرة جربة التونسية.', '/images/verified/djerba-island-nasa.jpg', 'NASA Earth Observatory (Public Domain)', 1, TRUE),
('DESTINATION', 'Erriadh & Djerbahood', 'Erriadh & Djerbahood', 'الرياض وجربة هود', 'Ruelles blanches traditionnelles et art mural à Erriadh.', 'Traditional whitewashed alleys and street art in Erriadh.', 'الأزقة البيضاء التقليدية والفنون الجدارية في الرياض.', '/images/verified/djerba-erriadh.jpg', 'Wikimedia Commons (CC BY-SA)', 2, TRUE),
('DESTINATION', 'Patrimoine de Guellala', 'Guellala Heritage', 'تراث قلالة', 'Architecture et artisanat traditionnel de Guellala.', 'Traditional pottery heritage and architecture in Guellala.', 'التراث والفخار التقليدي في قلالة.', '/images/verified/djerba-guellala.jpg', 'Wikimedia Commons (CC BY-SA)', 3, TRUE),
('DESTINATION', 'Littoral de Sidi Yeti', 'Sidi Yeti Coastline', 'ساحل سيدي يتي', 'Côte méditerranéenne et eaux turquoise de Djerba.', 'Mediterranean coastline and turquoise waters of Djerba.', 'الساحل المتوسطي والمياه الفيروزية في جربة.', '/images/verified/djerba-sidi-yeti.jpg', 'Wikimedia Commons (CC BY-SA)', 4, TRUE),
('DESTINATION', 'Felouques de Djerba', 'Traditional Felouques', 'فلوكة جربة التقليدية', 'Embarcations traditionnelles au large de Djerba.', 'Traditional coastal boats off the shore of Djerba.', 'قوارب تقليدية قبالة سواحل جربة.', '/images/verified/djerba-felouques.jpg', 'Wikimedia Commons (CC BY-SA)', 5, TRUE);

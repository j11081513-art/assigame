package com.esgis2026.assigame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import com.esgis2026.assigame.repository.UtilisateurRepository;
import com.esgis2026.assigame.repository.VendeurRepository;
import com.esgis2026.assigame.repository.CategorieProduitRepository;
import com.esgis2026.assigame.repository.ProduitRepository;
import com.esgis2026.assigame.repository.TypeUtilisateurRepository;
import com.esgis2026.assigame.entity.Administrateur;
import com.esgis2026.assigame.entity.TypeUtilisateur;
import com.esgis2026.assigame.entity.CategorieProduit;
import com.esgis2026.assigame.entity.Produit;
import com.esgis2026.assigame.entity.Vendeur;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@SpringBootApplication
public class AssigameApplication {

	public static void main(String[] args) {
		SpringApplication.run(AssigameApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(
			UtilisateurRepository userRepository,
			VendeurRepository vendeurRepository,
			CategorieProduitRepository categorieRepository,
			ProduitRepository produitRepository,
			TypeUtilisateurRepository typeUtilisateurRepository) {
		return args -> {
			// 1. Initialiser les types d'utilisateur s'ils n'existent pas
			TypeUtilisateur adminType = null;
			TypeUtilisateur vendeurType = null;

			List<TypeUtilisateur> types = typeUtilisateurRepository.findAll();
			for (TypeUtilisateur t : types) {
				if ("Admin".equalsIgnoreCase(t.getLibelle_type_utilisateur())) adminType = t;
				if ("Vendeur".equalsIgnoreCase(t.getLibelle_type_utilisateur())) vendeurType = t;
			}

			if (adminType == null) {
				adminType = new TypeUtilisateur();
				adminType.setLibelle_type_utilisateur("Admin");
				adminType.setDescription_type_utilisateur("Administrateur de la plateforme");
				adminType = typeUtilisateurRepository.save(adminType);
			}

			if (vendeurType == null) {
				vendeurType = new TypeUtilisateur();
				vendeurType.setLibelle_type_utilisateur("Vendeur");
				vendeurType.setDescription_type_utilisateur("Vendeur inscrit sur la plateforme");
				vendeurType = typeUtilisateurRepository.save(vendeurType);
			}

			// 2. Initialiser l'admin s'il n'existe pas
			if (userRepository.findByLogin("superadmin").isEmpty()) {
				Administrateur admin = new Administrateur();
				admin.setLogin_utilisateur("superadmin");
				admin.setPassword_utilisateur("admin123");
				admin.setNom_utilisateur("Administrateur");
				admin.setPrenom_utilisateur("Principal");
				admin.setMail_utilisateur("admin@assigame.com");
				admin.setSexe_utilisateur("M");
				admin.setTelephone_utilisateur("00000000");
				admin.setType_utilisateur(adminType);
				userRepository.save(admin);
				System.out.println("=====================================");
				System.out.println("COMPTE ADMIN CREE : login=superadmin / mdp=admin123");
				System.out.println("=====================================");
			}

			// 3. Initialiser les catégories si vides
			if (categorieRepository.count() == 0) {
				String[][] cats = {
					{"Consoles", "Consoles de jeux de salon et portables (PS5, Xbox, Switch...)"},
					{"Jeux Vidéo", "Jeux physiques et digitaux pour toutes les plateformes"},
					{"Ordinateurs", "Laptops gaming, ultrabooks et ordinateurs de bureau"},
					{"Accessoires", "Manettes, casques, claviers, souris et écrans"},
					{"Téléphones", "Smartphones haut de gamme et gaming"}
				};
				for (String[] c : cats) {
					CategorieProduit cat = new CategorieProduit();
					cat.setNom_categorieproduit(c[0]);
					cat.setDescription(c[1]);
					categorieRepository.save(cat);
				}
			}

			// 4. Initialiser des vendeurs réalistes si vides
			if (vendeurRepository.count() == 0) {
				String[][] vends = {
					{"VND-GZONE1", "Gamer Zone", "2250700000001", "Abidjan, Cocody", "Ivoirienne"},
					{"VND-TTECH2", "Togo Tech", "22890000002", "Lomé, Deckon", "Togolaise"},
					{"VND-BRETRO3", "Bénin Retro", "22960000003", "Cotonou, Ganhi", "Béninoise"},
					{"VND-SENPLAY4", "Sénégal Play", "221770000004", "Dakar, Plateau", "Sénégalaise"},
					{"VND-EGAMING5", "Espace Gaming", "237600000005", "Douala, Akwa", "Camerounaise"}
				};
				for (String[] v : vends) {
					Vendeur vend = new Vendeur();
					vend.setLogin_utilisateur(v[0]);
					vend.setPassword_utilisateur(v[0]);
					vend.setNom_utilisateur(v[1]);
					vend.setPrenom_utilisateur("Boutique");
					vend.setMail_utilisateur(v[1].toLowerCase().replace(" ", "") + "@email.com");
					vend.setSexe_utilisateur("M");
					vend.setTelephone_utilisateur(v[2]);
					vend.setResidence_utilisateur(v[3]);
					vend.setNomBoutique(v[1]);
					vend.setCoordonneesBoutique(v[3]);
					vend.setAge(28);
					vend.setNationalite(v[4]);
					vend.setType_utilisateur(vendeurType);
					vendeurRepository.save(vend);
				}
			}

			// 5. Initialiser 50 produits réalistes si vides
			if (produitRepository.count() == 0) {
				List<CategorieProduit> listCats = categorieRepository.findAll();
				List<Vendeur> listVends = vendeurRepository.findAll();

				if (!listCats.isEmpty() && !listVends.isEmpty()) {
					// Données brutes des 50 produits : [Nom, Description, Prix, NomCatégorie]
					String[][] prods = {
						// Consoles (Catégorie 0)
						{"PlayStation 5 Standard", "Console Sony 825 Go avec lecteur de disque, manette DualSense incluse. Neuve.", "395000", "Consoles"},
						{"Xbox Series X", "Console Microsoft 1 To, véritable 4K gaming, 120 FPS. Garantie 12 mois.", "380000", "Consoles"},
						{"Nintendo Switch OLED", "Écran OLED 7 pouces, 64 Go de stockage, Joy-Con Blancs. Importée.", "220000", "Consoles"},
						{"ASUS ROG Ally Z1 Extreme", "Console portable Windows 11, écran 120Hz 1080p, performances de pointe.", "450000", "Consoles"},
						{"Steam Deck OLED 512 Go", "Console portable Valve, écran OLED, autonomie améliorée. État propre.", "420000", "Consoles"},
						{"PlayStation 4 Pro 1 To", "Console PS4 Pro d'occasion, livrée avec 2 manettes et 3 jeux physiques.", "160000", "Consoles"},
						{"Xbox Series S 512 Go", "Console de salon 100% digitale, ultra compacte. Parfaite pour le Game Pass.", "210000", "Consoles"},
						{"PlayStation 5 Slim Digital", "Nouveau modèle Sony plus compact, 1 To SSD, édition digitale.", "360000", "Consoles"},
						{"Nintendo Switch Lite", "Console exclusivement portable, coloris bleu turquoise. Parfait état.", "115000", "Consoles"},
						{"Xbox One S 1 To", "Console d'occasion très propre, fournie avec câble HDMI et 1 manette.", "95000", "Consoles"},

						// Téléphones (Catégorie 4)
						{"iPhone 15 Pro Max 256 Go", "Smartphone Apple titane naturel, batterie 100%, garanti Apple.", "780000", "Téléphones"},
						{"Samsung Galaxy S24 Ultra", "Écran 120Hz Dynamic AMOLED, stylet S-Pen inclus, 12 Go RAM. Noir.", "690000", "Téléphones"},
						{"Google Pixel 8 Pro", "Appareil photo d'exception, Android pur, 128 Go de stockage. Couleur bleu.", "450000", "Téléphones"},
						{"OnePlus 12 5G", "16 Go RAM, 512 Go stockage, processeur Snapdragon 8 Gen 3. Super chargeur 100W.", "410000", "Téléphones"},
						{"Xiaomi 14 Ultra", "Optiques professionnelles Leica, 16 Go RAM, capteur photo géant.", "590000", "Téléphones"},
						{"ASUS ROG Phone 8", "Le smartphone gaming ultime, gâchettes tactiles, refroidissement actif.", "550000", "Téléphones"},
						{"RedMagic 9 Pro", "Design futuriste, ventilateur intégré, batterie 6500 mAh pour de longues sessions.", "480000", "Téléphones"},
						{"iPhone 14 128 Go", "Très bon état, batterie 92%, fourni avec boîte et chargeur d'origine.", "390000", "Téléphones"},
						{"Samsung Galaxy A55 5G", "Milieu de gamme performant, superbe autonomie, étanche IP67. Neuf.", "210000", "Téléphones"},
						{"Poco F6 Pro", "Performances exceptionnelles à prix réduit, écran AMOLED WQHD+ 120Hz.", "290000", "Téléphones"},

						// Ordinateurs (Catégorie 2)
						{"MacBook Pro M3 Pro 14\"", "Puce M3 Pro, 18 Go RAM, 512 Go SSD, couleur Noir Sidéral. Batterie 100%.", "1450000", "Ordinateurs"},
						{"ASUS ROG Strix G16", "Intel Core i7-13th, RTX 4060, 16 Go RAM, SSD 512 Go. Écran 165Hz.", "890000", "Ordinateurs"},
						{"Lenovo Legion Pro 5", "AMD Ryzen 7, RTX 4070, 32 Go RAM, SSD 1 To. Excellent système de refroidissement.", "990000", "Ordinateurs"},
						{"MSI Raider GE78", "Intel Core i9-13th, RTX 4080, 32 Go RAM, écran 17 pouces 240Hz. Machine ultime.", "1750000", "Ordinateurs"},
						{"Acer Predator Helios 16", "Intel Core i7, RTX 4060, 16 Go RAM, clavier RGB 4 zones.", "790000", "Ordinateurs"},
						{"Dell Alienware m16", "Performances extrêmes, châssis métal, RTX 4070, clavier mécanique CherryMX.", "1150000", "Ordinateurs"},
						{"HP Victus 16", "AMD Ryzen 5, RTX 4050, 16 Go RAM, parfait pour débuter le gaming PC.", "490000", "Ordinateurs"},
						{"MacBook Air M2 13\"", "Puce M2, 8 Go RAM, 256 Go SSD, couleur Gris Sidéral. Très léger et autonome.", "580000", "Ordinateurs"},
						{"Razer Blade 16", "Écran Mini-LED double mode, RTX 4090, 32 Go RAM, le summum du PC portable.", "2450000", "Ordinateurs"},
						{"Mini PC de Bureau Intel i7", "Format ultra compact, 16 Go RAM, 512 Go SSD. Idéal bureautique et émulation.", "240000", "Ordinateurs"},

						// Accessoires (Catégorie 3)
						{"Manette PS5 DualSense Edge", "Manette pro personnalisable, palettes arrière, sticks remplaçables.", "140000", "Accessoires"},
						{"SteelSeries Arctis Nova Pro", "Casque audio sans fil haute fidélité avec réduction de bruit active.", "195000", "Accessoires"},
						{"Clavier Razer BlackWidow V4", "Clavier mécanique gaming, switches jaunes silencieux, repose-poignet.", "95000", "Accessoires"},
						{"Souris Logitech G Pro X Superlight", "Souris gaming sans fil ultra légère (60g), capteur HERO 25K.", "75000", "Accessoires"},
						{"Tapis de souris XXL RGB Corsair", "Dimensions 930mm x 400mm, contour lumineux RGB personnalisable.", "25000", "Accessoires"},
						{"SSD NVMe Samsung 990 Pro 2 To", "Vitesse de lecture 7450 Mo/s, idéal pour étendre le stockage de la PS5.", "110000", "Accessoires"},
						{"Dock de charge officiel Sony", "Permet de charger deux manettes DualSense simultanément.", "18000", "Accessoires"},
						{"Casque VR Meta Quest 3 128 Go", "Casque de réalité mixte autonome, pas besoin de PC. Neuf en boîte.", "380000", "Accessoires"},
						{"Volant de course Logitech G29", "Volant à retour de force avec pédalier pour PS5, PS4 et PC.", "185000", "Accessoires"},
						{"Chaise Gaming Secretlab TITAN Evo", "Design ergonomique haut de gamme, simili-cuir hybride, soutien lombaire.", "320000", "Accessoires"},

						// Jeux Vidéo (Catégorie 1)
						{"GTA V Édition Premium (PS5)", "Le grand classique de Rockstar optimisé en 4K 60FPS sur PS5. Neuf sous blister.", "18000", "Jeux Vidéo"},
						{"EA Sports FC 24 (PS5)", "Le dernier jeu de football d'EA avec le moteur HyperMotionV. Version française.", "22000", "Jeux Vidéo"},
						{"Elden Ring (Xbox Series X)", "Le chef d'œuvre de FromSoftware, élu jeu de l'année. Version physique.", "25000", "Jeux Vidéo"},
						{"Zelda: Tears of the Kingdom", "Exclusivité Nintendo Switch, suite directe de Breath of the Wild. Sous blister.", "35000", "Jeux Vidéo"},
						{"Marvel's Spider-Man 2 (PS5)", "Incarnez Peter Parker et Miles Morales dans une aventure palpitante. VF.", "30000", "Jeux Vidéo"},
						{"Resident Evil 4 Remake (PS5)", "Le remake légendaire du survival horror entièrement modernisé.", "24000", "Jeux Vidéo"},
						{"Hogwarts Legacy (PS5)", "Aventure en monde ouvert dans l'univers de Harry Potter. Neuf.", "26000", "Jeux Vidéo"},
						{"Red Dead Redemption 2 (PS4)", "Chef d'œuvre en monde ouvert de Rockstar Games. Compatible PS5.", "15000", "Jeux Vidéo"},
						{"God of War Ragnarok (PS5)", "La conclusion de la saga nordique de Kratos et Atreus. Version physique.", "28000", "Jeux Vidéo"},
						{"Cyberpunk 2077 Ultimate (Xbox)", "Inclut le jeu de base et l'extension acclamée Phantom Liberty.", "32000", "Jeux Vidéo"}
					};

					Random rand = new Random();
					for (int i = 0; i < prods.length; i++) {
						String[] p = prods[i];
						Produit produit = new Produit();
						produit.setNom_produit(p[0]);
						produit.setDescription(p[1]);
						produit.setPrix(Double.parseDouble(p[2]));
						produit.setQuantite(rand.nextInt(10) + 1);
						produit.setGarantieMois(rand.nextInt(12) + 1);
						produit.setStatut("VALIDE");
						produit.setDate_ajout(LocalDateTime.now().minusDays(rand.nextInt(30)));

						// Assigner la catégorie correspondante
						String catName = p[3];
						CategorieProduit selectedCat = listCats.stream()
							.filter(c -> c.getNom_categorieproduit().equals(catName))
							.findFirst()
							.orElse(listCats.get(rand.nextInt(listCats.size())));
						produit.setCategorie_produit(selectedCat);

						// Assigner un vendeur au hasard
						Vendeur selectedVendeur = listVends.get(rand.nextInt(listVends.size()));
						produit.setVendeur(selectedVendeur);

						produitRepository.save(produit);
					}
					System.out.println("=====================================");
					System.out.println("50 PRODUITS DE TEST INSERES AVEC SUCCES !");
					System.out.println("=====================================");
				}
			}
		};
	}

}

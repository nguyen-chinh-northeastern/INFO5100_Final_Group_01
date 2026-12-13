/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Business.DeliveryCarrier;

import com.github.javafaker.Faker;

/**
 *
 * @author Rachel Macaulay
 * @author Chinh Nguyen (update)
 */

public class DestinationHubUtil {

    // Convenience overload for live orders when customer deliveryAddress is already provided
    public static String[] resolveRegionalRoute(String destinationCountry) {
        return resolveRegionalRoute(destinationCountry, null);
    }
    
    // Returns [customsPort, dispatchHub, fakerLocalAddress]
    public static String[] resolveRegionalRoute(String destinationCountry, Faker faker) {
        String country = destinationCountry != null ? destinationCountry.trim() : "United States";
        String street = (faker != null) ? faker.address().streetAddress() : "100 Central Logistics Way";
        String zip = (faker != null) ? faker.number().digits(5) : "90012";

        switch (country) {
            case "Canada":
                return new String[]{
                    "Toronto Pearson International Cargo Customs, Mississauga, ON",
                    "SwiftGlobal Canada Hub, Etobicoke, Toronto, ON",
                    street + ", Toronto, ON M5V 2T6, Canada"
                };
            case "Mexico":
                return new String[]{
                    "Mexico City International Cargo Customs (MEX), Venustiano Carranza, Mexico",
                    "SwiftGlobal Mexico Hub, Azcapotzalco, Mexico City, Mexico",
                    street + ", 06600 Ciudad de Mexico, Mexico"
                };
            case "United Kingdom":
                return new String[]{
                    "London Heathrow Cargo Centre Customs, Hounslow, UK",
                    "SwiftGlobal UK Hub, Park Royal, London, UK",
                    street + ", London SW1A 1AA, United Kingdom"
                };
            case "Germany":
                return new String[]{
                    "Frankfurt Airport Cargo Customs (FRA), Frankfurt, Germany",
                    "SwiftGlobal EU Central Hub, Frankfurt am Main, Germany",
                    street + ", 60311 Frankfurt, Germany"
                };
            case "France":
                return new String[]{
                    "Paris Charles de Gaulle Cargo Customs (CDG), Roissy, France",
                    "SwiftGlobal France Hub, Saint-Denis, Paris, France",
                    street + ", 75001 Paris, France"
                };
            case "Spain":
                return new String[]{
                    "Madrid-Barajas Cargo Customs (MAD), Madrid, Spain",
                    "SwiftGlobal Iberia Hub, Coslada, Madrid, Spain",
                    street + ", 28001 Madrid, Spain"
                };
            case "Italy":
                return new String[]{
                    "Milan Malpensa Cargo City Customs (MXP), Ferno, Italy",
                    "SwiftGlobal Italy Hub, Segrate, Milan, Italy",
                    street + ", 20121 Milano MI, Italy"
                };
            case "Greece":
                return new String[]{
                    "Athens International Cargo Customs (ATH), Spata, Greece",
                    "SwiftGlobal Greece Hub, Aspropyrgos, Athens, Greece",
                    street + ", 105 57 Athens, Greece"
                };
            case "Portugal":
                return new String[]{
                    "Lisbon Humberto Delgado Cargo Customs (LIS), Lisbon, Portugal",
                    "SwiftGlobal Portugal Hub, Prior Velho, Lisbon, Portugal",
                    street + ", 1100-148 Lisboa, Portugal"
                };
            case "Switzerland":
                return new String[]{
                    "Zurich Airport Cargo Customs (ZRH), Kloten, Switzerland",
                    "SwiftGlobal Swiss Hub, Opfikon, Zurich, Switzerland",
                    street + ", 8001 Zurich, Switzerland"
                };
            case "Australia":
                return new String[]{
                    "Sydney Kingsford Smith Cargo Customs, Mascot NSW, Australia",
                    "SwiftGlobal Oceania Hub, Alexandria NSW, Australia",
                    street + ", Sydney NSW 2000, Australia"
                };
            case "Singapore":
                return new String[]{
                    "Singapore Changi Airfreight Centre Customs (SIN), Singapore",
                    "SwiftGlobal ASEAN Hub, Tampines Logistics Park, Singapore",
                    street + ", Singapore 529509"
                };
            case "Japan":
                return new String[]{
                    "Tokyo Narita International Cargo Customs, Narita, Chiba, Japan",
                    "SwiftGlobal Japan Hub, Koto-ku, Tokyo, Japan",
                    street + ", Minato-ku, Tokyo 105-0001, Japan"
                };
            case "South Korea":
                return new String[]{
                    "Incheon International Cargo Terminal Customs (ICN), Incheon, South Korea",
                    "SwiftGlobal Korea Hub, Gimpo Logistics Complex, Seoul, South Korea",
                    street + ", Jung-gu, Seoul 04524, South Korea"
                };
            default: // "United States"
                return new String[]{
                    "LAX International Cargo Terminal, Los Angeles, CA",
                    "SwiftGlobal Logistics Hub, Downtown Los Angeles, CA",
                    street + ", Los Angeles, CA " + zip
                };
        }
    }
}

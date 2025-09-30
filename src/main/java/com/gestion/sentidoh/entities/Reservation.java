package com.gestion.sentidoh.entities;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;



@NoArgsConstructor
@AllArgsConstructor
@Entity

public class Reservation {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    private String reservationCode;
	    private String roomNumber;

	    private LocalDate checkInDate;
	    private LocalDate checkOutDate;

	    private String loginToken;
	    private boolean tokenUsed = false;

	    @ManyToOne
	    @JoinColumn(name = "client_id", nullable=false)
	    @JsonIgnore 
	    private Client client;

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getReservationCode() {
			return reservationCode;
		}

		public void setReservationCode(String reservationCode) {
			this.reservationCode = reservationCode;
		}

		public String getRoomNumber() {
			return roomNumber;
		}

		public void setRoomNumber(String roomNumber) {
			this.roomNumber = roomNumber;
		}

		public LocalDate getCheckInDate() {
			return checkInDate;
		}

		public void setCheckInDate(LocalDate checkInDate) {
			this.checkInDate = checkInDate;
		}

		public LocalDate getCheckOutDate() {
			return checkOutDate;
		}

		public void setCheckOutDate(LocalDate checkOutDate) {
			this.checkOutDate = checkOutDate;
		}

		public String getLoginToken() {
			return loginToken;
		}

		public void setLoginToken(String loginToken) {
			this.loginToken = loginToken;
		}

		public boolean isTokenUsed() {
			return tokenUsed;
		}

		public void setTokenUsed(boolean tokenUsed) {
			this.tokenUsed = tokenUsed;
		}

		public Client getClient() {
			return client;
		}

		public void setClient(Client client) {
			this.client = client;
		}
	    
	 
}

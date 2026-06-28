package com.wipro.ucms.service;

import java.util.ArrayList;

import com.wipro.ucms.entity.Complaint;
import com.wipro.ucms.entity.ComplaintUpdate;
import com.wipro.ucms.entity.Technician;
import com.wipro.ucms.util.ComplaintNotFoundException;
import com.wipro.ucms.util.InvalidComplaintOperationException;
import com.wipro.ucms.util.TechnicianNotFoundException;

public class ComplaintService {

    private ArrayList<Complaint> complaints;
    private ArrayList<Technician> technicians;
    private ArrayList<ComplaintUpdate> updates;

    public ComplaintService(ArrayList<Complaint> complaints,
                            ArrayList<Technician> technicians,
                            ArrayList<ComplaintUpdate> updates) {

        this.complaints = complaints;
        this.technicians = technicians;
        this.updates = updates;
    }

    public void registerComplaint(Complaint c)
            throws InvalidComplaintOperationException {

        if (c.getDescription() == null ||
            c.getDescription().trim().isEmpty()) {

            throw new InvalidComplaintOperationException(
                    "Complaint description cannot be empty.");
        }

        c.setStatus("OPEN");
        complaints.add(c);
    }

    public Complaint findComplaint(String complaintId)
            throws ComplaintNotFoundException {

        for (Complaint complaint : complaints) {

            if (complaint.getComplaintId().equals(complaintId)) {
                return complaint;
            }
        }

        throw new ComplaintNotFoundException(
                "Complaint ID not found.");
    }
     	
    public Technician findTechnician(String technicianId)
            throws TechnicianNotFoundException {

        for (Technician technician : technicians) {

            if (technician.getTechnicianId().equals(technicianId)) {
                return technician;
            }
        }

        throw new TechnicianNotFoundException(
                "Technician ID not found.");
    }
    public void assignTechnician(String complaintId, String technicianId)
            throws ComplaintNotFoundException, TechnicianNotFoundException {

        Complaint complaint = findComplaint(complaintId);
        Technician technician = findTechnician(technicianId);

        complaint.setTechnicianId(technician.getTechnicianId());
        complaint.setStatus("IN_PROGRESS");
    }

    public void updateComplaintStatus(String complaintId, String newStatus)
            throws ComplaintNotFoundException,
                   InvalidComplaintOperationException {

        Complaint complaint = findComplaint(complaintId);

        String currentStatus = complaint.getStatus();

        if (currentStatus.equals("OPEN")) {

            if (!newStatus.equals("IN_PROGRESS")) {
                throw new InvalidComplaintOperationException(
                        "Complaint can only move from OPEN to IN_PROGRESS.");
            }

        }

        else if (currentStatus.equals("IN_PROGRESS")) {

            if (!newStatus.equals("RESOLVED")) {
                throw new InvalidComplaintOperationException(
                        "Complaint can only move from IN_PROGRESS to RESOLVED.");
            }

        }

        else if (currentStatus.equals("RESOLVED")) {

            if (!newStatus.equals("CLOSED")) {
                throw new InvalidComplaintOperationException(
                        "Complaint can only move from RESOLVED to CLOSED.");
            }

        }

        else if (currentStatus.equals("CLOSED")) {

            throw new InvalidComplaintOperationException(
                    "Complaint is already CLOSED.");
        }

        complaint.setStatus(newStatus);
    }
    public void addComplaintUpdate(ComplaintUpdate update)
            throws ComplaintNotFoundException,
                   InvalidComplaintOperationException {

        findComplaint(update.getComplaintId());

        if (update.getNotes() == null ||
            update.getNotes().trim().isEmpty()) {

            throw new InvalidComplaintOperationException(
                    "Update notes cannot be empty.");
        }

        updates.add(update);
    }

    public ArrayList<ComplaintUpdate> getComplaintHistory(String complaintId)
            throws ComplaintNotFoundException {

        findComplaint(complaintId);

        ArrayList<ComplaintUpdate> history = new ArrayList<>();

        for (ComplaintUpdate update : updates) {

            if (update.getComplaintId().equals(complaintId)) {
                history.add(update);
            }
        }

        return history;
    }

    public String generateComplaintSummary(String complaintId) {

        try {

            Complaint complaint = findComplaint(complaintId);

            String latestUpdate = "No updates available";

            for (ComplaintUpdate update : updates) {

                if (update.getComplaintId().equals(complaintId)) {
                    latestUpdate = update.getNotes();
                }
            }

            String summary = "";
            summary += "Complaint ID : " + complaint.getComplaintId() + "\n";
            summary += "Citizen Name : " + complaint.getCitizenName() + "\n";
            summary += "Category : " + complaint.getCategory() + "\n";
            summary += "Description : " + complaint.getDescription() + "\n";
            summary += "Status : " + complaint.getStatus() + "\n";
            summary += "Technician ID : " + complaint.getTechnicianId() + "\n";
            summary += "Latest Update : " + latestUpdate;

            return summary;

        } catch (ComplaintNotFoundException e) {
            return e.getMessage();
        }
    }

}
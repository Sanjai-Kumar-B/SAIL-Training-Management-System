import { useState, useEffect } from 'react';
import { Star, Send, X, TrendingUp, Users, CheckCircle, Clock } from 'lucide-react';
import api from '../services/api';

/**
 * Feedback Management Screen
 * 
 * Features:
 * - Program selection
 * - Statistics panel (total, pending, submitted, average rating)
 * - Eligible employees list (attended but no feedback)
 * - Feedback submission modal with star ratings
 */
const FeedbackManagement = () => {
    const [programs, setPrograms] = useState([]);
    const [selectedProgram, setSelectedProgram] = useState(null);
    const [eligibleEmployees, setEligibleEmployees] = useState([]);
    const [stats, setStats] = useState(null);
    const [loading, setLoading] = useState(false);
    const [showModal, setShowModal] = useState(false);
    const [selectedEmployee, setSelectedEmployee] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');

    // Feedback form state
    const [feedbackForm, setFeedbackForm] = useState({
        overallRating: 0,
        contentRating: 0,
        trainerRating: 0,
        facilitiesRating: 0,
        relevanceRating: 0,
        comments: '',
        mostUseful: '',
        suggestions: ''
    });

    // Load programs on mount
    useEffect(() => {
        loadPrograms();
    }, []);

    // Load data when program changes
    useEffect(() => {
        if (selectedProgram) {
            loadEligibleEmployees();
            loadStats();
        }
    }, [selectedProgram]);

    const loadPrograms = async () => {
        try {
            const data = await api.getAllPrograms();
            setPrograms(data);
        } catch (error) {
            console.error('Error loading programs:', error);
        }
    };

    const loadEligibleEmployees = async () => {
        if (!selectedProgram) return;

        setLoading(true);
        try {
            const data = await api.getEligibleEmployees(selectedProgram.id);
            setEligibleEmployees(data);
        } catch (error) {
            console.error('Error loading eligible employees:', error);
        } finally {
            setLoading(false);
        }
    };

    const loadStats = async () => {
        if (!selectedProgram) return;

        try {
            const data = await api.getFeedbackStats(selectedProgram.id);
            setStats(data);
        } catch (error) {
            console.error('Error loading stats:', error);
        }
    };

    const openFeedbackModal = (employee) => {
        setSelectedEmployee(employee);
        setShowModal(true);
        // Reset form
        setFeedbackForm({
            overallRating: 0,
            contentRating: 0,
            trainerRating: 0,
            facilitiesRating: 0,
            relevanceRating: 0,
            comments: '',
            mostUseful: '',
            suggestions: ''
        });
    };

    const closeFeedbackModal = () => {
        setShowModal(false);
        setSelectedEmployee(null);
    };

    const handleSubmitFeedback = async (e) => {
        e.preventDefault();

        if (feedbackForm.overallRating === 0) {
            alert('Please provide an overall rating');
            return;
        }

        try {
            const feedbackData = {
                programId: selectedProgram.id,
                programCode: selectedProgram.programCode,
                programTitle: selectedProgram.programTitle,
                employeeNumber: selectedEmployee.employeeNumber,
                ...feedbackForm
            };

            await api.submitFeedback(feedbackData);
            alert('Feedback submitted successfully!');
            closeFeedbackModal();
            loadEligibleEmployees(); // Refresh list
            loadStats(); // Refresh stats
        } catch (error) {
            console.error('Error submitting feedback:', error);
            alert('Error submitting feedback: ' + (error.message || 'Unknown error'));
        }
    };

    const filteredEmployees = eligibleEmployees.filter(emp =>
        emp.employeeName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
        emp.employeeNumber?.toLowerCase().includes(searchTerm.toLowerCase())
    );

    return (
        <div className="min-h-screen bg-gray-50 p-6">
            <div className="max-w-7xl mx-auto">
                {/* Header */}
                <div className="mb-6">
                    <h1 className="text-3xl font-bold text-gray-900">Feedback Management</h1>
                    <p className="text-gray-600 mt-1">Collect training feedback from employees</p>
                </div>

                {/* Program Selection */}
                <div className="bg-white rounded-lg shadow-sm p-6 mb-6">
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                        Select Program
                    </label>
                    <select
                        value={selectedProgram?.id || ''}
                        onChange={(e) => {
                            const program = programs.find(p => p.id === parseInt(e.target.value));
                            setSelectedProgram(program);
                        }}
                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    >
                        <option value="">-- Select Program --</option>
                        {programs.map(program => (
                            <option key={program.id} value={program.id}>
                                {program.programCode} - {program.programTitle}
                            </option>
                        ))}
                    </select>
                </div>

                {selectedProgram && (
                    <>
                        {/* Statistics Panel */}
                        {stats && (
                            <div className="grid grid-cols-1 md:grid-cols-5 gap-4 mb-6">
                                <StatCard
                                    icon={<Users className="w-6 h-6" />}
                                    label="Total Feedback"
                                    value={stats.total}
                                    color="blue"
                                />
                                <StatCard
                                    icon={<Clock className="w-6 h-6" />}
                                    label="Pending"
                                    value={stats.pending}
                                    color="yellow"
                                />
                                <StatCard
                                    icon={<CheckCircle className="w-6 h-6" />}
                                    label="Submitted"
                                    value={stats.submitted}
                                    color="green"
                                />
                                <StatCard
                                    icon={<TrendingUp className="w-6 h-6" />}
                                    label="Average Rating"
                                    value={stats.averageRating.toFixed(1)}
                                    color="purple"
                                    suffix="/5"
                                />
                                <StatCard
                                    icon={<Users className="w-6 h-6" />}
                                    label="Eligible"
                                    value={eligibleEmployees.length}
                                    color="indigo"
                                />
                            </div>
                        )}

                        {/* Eligible Employees List */}
                        <div className="bg-white rounded-lg shadow-sm p-6">
                            <div className="flex justify-between items-center mb-4">
                                <h2 className="text-xl font-semibold text-gray-900">
                                    Eligible Employees ({filteredEmployees.length})
                                </h2>
                                <input
                                    type="text"
                                    placeholder="Search employees..."
                                    value={searchTerm}
                                    onChange={(e) => setSearchTerm(e.target.value)}
                                    className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                                />
                            </div>

                            {loading ? (
                                <div className="text-center py-12">
                                    <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
                                    <p className="text-gray-600 mt-4">Loading employees...</p>
                                </div>
                            ) : filteredEmployees.length === 0 ? (
                                <div className="text-center py-12">
                                    <Users className="w-16 h-16 text-gray-400 mx-auto mb-4" />
                                    <p className="text-gray-600">No eligible employees found</p>
                                    <p className="text-sm text-gray-500 mt-2">
                                        All employees have submitted feedback or no attendance records exist
                                    </p>
                                </div>
                            ) : (
                                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                                    {filteredEmployees.map(employee => (
                                        <EmployeeCard
                                            key={employee.employeeNumber}
                                            employee={employee}
                                            onSubmitFeedback={() => openFeedbackModal(employee)}
                                        />
                                    ))}
                                </div>
                            )}
                        </div>
                    </>
                )}

                {!selectedProgram && (
                    <div className="bg-white rounded-lg shadow-sm p-12 text-center">
                        <Users className="w-16 h-16 text-gray-400 mx-auto mb-4" />
                        <p className="text-gray-600 text-lg">Select a program to view eligible employees</p>
                    </div>
                )}
            </div>

            {/* Feedback Modal */}
            {showModal && selectedEmployee && (
                <FeedbackModal
                    employee={selectedEmployee}
                    program={selectedProgram}
                    feedbackForm={feedbackForm}
                    setFeedbackForm={setFeedbackForm}
                    onSubmit={handleSubmitFeedback}
                    onClose={closeFeedbackModal}
                />
            )}
        </div>
    );
};

// Statistics Card Component
const StatCard = ({ icon, label, value, color, suffix = '' }) => {
    const colorClasses = {
        blue: 'bg-blue-50 text-blue-600',
        green: 'bg-green-50 text-green-600',
        yellow: 'bg-yellow-50 text-yellow-600',
        purple: 'bg-purple-50 text-purple-600',
        indigo: 'bg-indigo-50 text-indigo-600'
    };

    return (
        <div className="bg-white rounded-lg shadow-sm p-6">
            <div className={`inline-flex p-3 rounded-lg ${colorClasses[color]} mb-3`}>
                {icon}
            </div>
            <p className="text-sm text-gray-600 mb-1">{label}</p>
            <p className="text-2xl font-bold text-gray-900">
                {value}{suffix}
            </p>
        </div>
    );
};

// Employee Card Component
const EmployeeCard = ({ employee, onSubmitFeedback }) => {
    return (
        <div className="border border-gray-200 rounded-lg p-4 hover:shadow-md transition-shadow">
            <div className="flex justify-between items-start mb-3">
                <div>
                    <h3 className="font-semibold text-gray-900">{employee.employeeName}</h3>
                    <p className="text-sm text-gray-600">{employee.employeeNumber}</p>
                    {employee.department && (
                        <p className="text-xs text-gray-500 mt-1">{employee.department}</p>
                    )}
                </div>
            </div>
            <button
                onClick={onSubmitFeedback}
                className="w-full bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors flex items-center justify-center gap-2"
            >
                <Send className="w-4 h-4" />
                Submit Feedback
            </button>
        </div>
    );
};

// Star Rating Component
const StarRating = ({ rating, setRating, label, required = false }) => {
    return (
        <div className="mb-4">
            <label className="block text-sm font-medium text-gray-700 mb-2">
                {label} {required && <span className="text-red-500">*</span>}
            </label>
            <div className="flex gap-2">
                {[1, 2, 3, 4, 5].map(star => (
                    <button
                        key={star}
                        type="button"
                        onClick={() => setRating(star)}
                        className="focus:outline-none transition-transform hover:scale-110"
                    >
                        <Star
                            className={`w-8 h-8 ${star <= rating
                                    ? 'fill-yellow-400 text-yellow-400'
                                    : 'text-gray-300'
                                }`}
                        />
                    </button>
                ))}
                <span className="ml-2 text-gray-600 self-center">
                    {rating > 0 ? `${rating}/5` : 'Not rated'}
                </span>
            </div>
        </div>
    );
};

// Feedback Modal Component
const FeedbackModal = ({ employee, program, feedbackForm, setFeedbackForm, onSubmit, onClose }) => {
    const updateRating = (field, value) => {
        setFeedbackForm(prev => ({ ...prev, [field]: value }));
    };

    const updateField = (field, value) => {
        setFeedbackForm(prev => ({ ...prev, [field]: value }));
    };

    return (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
            <div className="bg-white rounded-lg shadow-xl max-w-3xl w-full max-h-[90vh] overflow-y-auto">
                {/* Modal Header */}
                <div className="sticky top-0 bg-white border-b border-gray-200 px-6 py-4 flex justify-between items-center">
                    <div>
                        <h2 className="text-2xl font-bold text-gray-900">Submit Feedback</h2>
                        <p className="text-sm text-gray-600 mt-1">
                            {employee.employeeName} ({employee.employeeNumber})
                        </p>
                        <p className="text-xs text-gray-500">
                            {program.programCode} - {program.programTitle}
                        </p>
                    </div>
                    <button
                        onClick={onClose}
                        className="text-gray-400 hover:text-gray-600 transition-colors"
                    >
                        <X className="w-6 h-6" />
                    </button>
                </div>

                {/* Modal Body */}
                <form onSubmit={onSubmit} className="p-6">
                    {/* Overall Rating (Required) */}
                    <StarRating
                        rating={feedbackForm.overallRating}
                        setRating={(value) => updateRating('overallRating', value)}
                        label="Overall Rating"
                        required
                    />

                    <div className="border-t border-gray-200 my-6"></div>

                    {/* Detailed Ratings (Optional) */}
                    <h3 className="text-lg font-semibold text-gray-900 mb-4">Detailed Ratings (Optional)</h3>

                    <StarRating
                        rating={feedbackForm.contentRating}
                        setRating={(value) => updateRating('contentRating', value)}
                        label="Content Quality"
                    />

                    <StarRating
                        rating={feedbackForm.trainerRating}
                        setRating={(value) => updateRating('trainerRating', value)}
                        label="Trainer Effectiveness"
                    />

                    <StarRating
                        rating={feedbackForm.facilitiesRating}
                        setRating={(value) => updateRating('facilitiesRating', value)}
                        label="Facilities"
                    />

                    <StarRating
                        rating={feedbackForm.relevanceRating}
                        setRating={(value) => updateRating('relevanceRating', value)}
                        label="Relevance to Job"
                    />

                    <div className="border-t border-gray-200 my-6"></div>

                    {/* Comments */}
                    <h3 className="text-lg font-semibold text-gray-900 mb-4">Additional Comments</h3>

                    <div className="mb-4">
                        <label className="block text-sm font-medium text-gray-700 mb-2">
                            General Comments
                        </label>
                        <textarea
                            value={feedbackForm.comments}
                            onChange={(e) => updateField('comments', e.target.value)}
                            rows="3"
                            className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                            placeholder="Share your overall thoughts about the training..."
                        />
                    </div>

                    <div className="mb-4">
                        <label className="block text-sm font-medium text-gray-700 mb-2">
                            What was most useful?
                        </label>
                        <textarea
                            value={feedbackForm.mostUseful}
                            onChange={(e) => updateField('mostUseful', e.target.value)}
                            rows="3"
                            className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                            placeholder="What aspects of the training did you find most valuable?"
                        />
                    </div>

                    <div className="mb-6">
                        <label className="block text-sm font-medium text-gray-700 mb-2">
                            Suggestions for Improvement
                        </label>
                        <textarea
                            value={feedbackForm.suggestions}
                            onChange={(e) => updateField('suggestions', e.target.value)}
                            rows="3"
                            className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                            placeholder="How can we improve this training program?"
                        />
                    </div>

                    {/* Submit Button */}
                    <div className="flex gap-3">
                        <button
                            type="submit"
                            className="flex-1 bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition-colors font-semibold flex items-center justify-center gap-2"
                        >
                            <Send className="w-5 h-5" />
                            Submit Feedback
                        </button>
                        <button
                            type="button"
                            onClick={onClose}
                            className="px-6 py-3 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors font-semibold"
                        >
                            Cancel
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default FeedbackManagement;

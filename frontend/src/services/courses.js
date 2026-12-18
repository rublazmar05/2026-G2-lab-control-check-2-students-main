import api from "./api";

export const getCourseRanking = async (courseId) => {
    const res = await api.get(`/courses/${courseId}/ranking`);
    return res.data;
};

